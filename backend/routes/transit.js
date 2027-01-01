'use strict';
const { randomUUID } = require('node:crypto');
const { z } = require('zod');
const { deny } = require('../lib/auth');
const coordinates = z.object({
  latitude: z.number().min(-90).max(90),
  longitude: z.number().min(-180).max(180),
});
const ident = z.string().regex(/^[\w-]{1,80}$/);
const ping = coordinates.extend({
  bus_id: ident,
  trip_id: ident,
  speed_kmh: z.number().min(0).max(250),
  bearing: z.number().min(0).lt(360),
});
const request = z.object({
  trip_id: ident,
  board_stop_id: ident,
  exit_stop_id: ident,
  seat_count: z.int().min(1).max(40),
  selected_seats: z
    .array(z.union([z.int().positive(), z.string().regex(/^[A-J][1-4]$/)]))
    .min(1)
    .max(40),
});
function mountTransit(app, io, store, { auth, role, identify }) {
  const { get, run, transaction, seal, read, audit } = store;
  const positions = new Map();
  function currentPosition(bus) {
    const live = positions.get(bus);
    if (
      !live ||
      live.timestamp < Date.now() - 60000 ||
      !get("SELECT id FROM trips WHERE id=? AND bus=? AND status='running'", live.trip_id, bus)
    ) {
      positions.delete(bus);
      return;
    }
    return live;
  }
  app.get('/api/buses/live', (req, res) => {
    const list = [];
    for (const bus of positions.keys()) {
      const p = currentPosition(bus);
      if (p)
        list.push({
          busId: bus,
          busPlate: bus,
          routeNumber: p.route,
          latitude: p.latitude,
          longitude: p.longitude,
          speedKmh: p.speed_kmh,
          bearing: p.bearing,
          occupancyState: 'unknown',
          isCrowded: false,
          lastUpdated: new Date(p.timestamp).toISOString(),
        });
    }
    res.json(list);
  });
  io.use((socket, next) => {
    const user = identify(socket.handshake.auth?.token);
    if (!user) return next(Error('Sign in required'));
    socket.data.user = user;
    next();
  });
  io.on('connection', (socket) => {
    let last = 0;
    let bucket = 0;
    let starts = Date.now();
    function check() {
      if (Date.now() - starts > 60000) {
        starts = Date.now();
        bucket = 0;
      }
      if (++bucket > 120 || !identify(socket.handshake.auth.token)) {
        socket.disconnect(true);
        return false;
      }
      return true;
    }
    socket.on('passenger_track_bus', (data) => {
      if (!check() || !ident.safeParse(data?.bus_id).success) return;
      for (const room of socket.rooms) if (room.startsWith('bus:')) socket.leave(room);
      socket.join('bus:' + data.bus_id);
      const p = currentPosition(data.bus_id);
      if (p) socket.emit('bus_location_broadcast', p);
    });
    socket.on('driver_location_update', (data) => {
      if (!check() || Date.now() - last < 1000) return;
      const user = identify(socket.handshake.auth.token);
      const parsed = ping.safeParse(data);
      if (user?.role !== 'driver' || !parsed.success) return;
      const p = parsed.data;
      const trip = get(
        "SELECT route FROM trips WHERE id=? AND bus=? AND driver=? AND status='running'",
        p.trip_id,
        p.bus_id,
        user.id,
      );
      if (!trip) return;
      last = Date.now();
      const position = { ...p, route: trip.route, timestamp: last };
      positions.set(p.bus_id, position);
      io.to('bus:' + p.bus_id).emit('bus_location_broadcast', position);
    });
  });
  const sweep = setInterval(() => {
    for (const socket of io.sockets.sockets.values())
      if (!identify(socket.handshake.auth.token)) socket.disconnect(true);
    for (const bus of positions.keys()) currentPosition(bus);
  }, 15000);
  sweep.unref();
  function expire() {
    run("UPDATE bookings SET status='expired' WHERE status='pending' AND expires<=?", Date.now());
    run("DELETE FROM seats WHERE booking IN (SELECT id FROM bookings WHERE status='expired')");
  }
  app.post('/api/bookings', auth, role('passenger'), (req, res) => {
    const b = request.parse(req.body);
    const key = ident.parse(req.get('Idempotency-Key'));
    const seats = b.selected_seats.map((s) =>
      typeof s === 'number' ? s : (s.charCodeAt(0) - 65) * 4 + Number(s[1]),
    );
    if (seats.length !== b.seat_count || new Set(seats).size !== seats.length) deny(400);
    const result = transaction(() => {
      expire();
      const existing = get('SELECT * FROM bookings WHERE passenger=? AND request_key=?', req.user.id, key);
      if (existing) {
        if (
          JSON.stringify(read(existing.details, existing.id)) !== JSON.stringify(b) ||
          existing.status === 'expired'
        )
          deny(409);
        return { bookingId: existing.id, totalFare: existing.amount / 100, expires: existing.expires };
      }
      const trip = get("SELECT * FROM trips WHERE id=? AND status IN ('scheduled','running')", b.trip_id);
      if (!trip) deny(404);
      const stops = JSON.parse(trip.stops);
      if (
        !stops.includes(b.board_stop_id) ||
        stops.indexOf(b.board_stop_id) >= stops.indexOf(b.exit_stop_id) ||
        seats.some((n) => n > trip.capacity)
      )
        deny(400);
      if (get("SELECT count(*) n FROM bookings WHERE passenger=? AND status='pending'", req.user.id).n >= 3)
        deny(429);
      const id = randomUUID(),
        amount = trip.fare * b.seat_count,
        expires = Date.now() + 600000;
      run(
        "INSERT INTO bookings VALUES(?,?,?,?,?,?,?,'pending')",
        id,
        req.user.id,
        trip.id,
        key,
        seal(b, id),
        amount,
        expires,
      );
      for (const seat of seats) {
        if (!run('INSERT OR IGNORE INTO seats VALUES(?,?,?)', trip.id, seat, id).changes) deny(409);
      }
      audit(req.user.id, 'booking.held');
      return { bookingId: id, totalFare: amount / 100, expires };
    });
    res
      .status(201)
      .json({ ...result, paymentMethods: [], message: 'Seat hold only. Online payments unavailable.' });
  });
  // Only provider-confirmed settlement can issue a ticket. No merchant adapter is configured.
  app.post('/api/payments/:provider/create', auth, (req, res) => {
    const booking = get(
      'SELECT id FROM bookings WHERE id=? AND passenger=?',
      ident.parse(req.body.booking_id),
      req.user.id,
    );
    if (!booking) deny(404);
    deny(503);
  });
  app.post('/api/payments/:provider/callback', () => deny(503));
  return () => clearInterval(sweep);
}
module.exports = { mountTransit, coordinates };
