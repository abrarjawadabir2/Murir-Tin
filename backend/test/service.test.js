'use strict';
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { randomBytes, randomUUID } = require('node:crypto');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { once } = require('node:events');
const { io } = require('socket.io-client');
const { config } = require('../lib/store');
const { createService } = require('../server');

const key = () => randomBytes(32).toString('hex');
const credentials = (i) => ({
  username: 'tester' + i,
  full_name: 'Demo Tester',
  email: 'test' + i + '@example.org',
  phone_number: '+880170000000' + i,
  password: 'only for local tests ' + i,
});
async function fixture(t) {
  const folder = fs.mkdtempSync(path.join(os.tmpdir(), 'murir-'));
  const env = {
    DB_PATH: path.join(folder, 'test.sqlite'),
    JWT_ACCESS_SECRET: key(),
    LOOKUP_KEY: key(),
    DATA_KEY: key(),
  };
  const deliveries = new Map();
  const settings = {
    ...config(env),
    deliver: async ({ destination, code }) => deliveries.set(destination, code),
  };
  let service;
  async function start() {
    service = createService(settings);
    service.server.listen(0, '127.0.0.1');
    await once(service.server, 'listening');
  }
  await start();
  t.after(async () => {
    await service.close();
    fs.rmSync(folder, { recursive: true, force: true });
  });
  const url = () => 'http://127.0.0.1:' + service.server.address().port;
  async function call(method, route, status, body, token, headers = {}) {
    const response = await fetch(url() + '/api/' + route, {
      method,
      headers: {
        'Content-Type': 'application/json',
        ...(token && { Authorization: 'Bearer ' + token }),
        ...headers,
      },
      body: JSON.stringify(body),
    });
    const data = await response.json();
    assert.equal(response.status, status, route + ': ' + (data.error ?? response.status));
    assert.equal(response.headers.get('cache-control'), 'no-store');
    return data;
  }
  const post = (route, status, data, token, headers) => call('POST', route, status, data, token, headers);
  const get = (route, status, token) => call('GET', route, status, undefined, token);
  async function register(i) {
    const b = credentials(i);
    for (const [kind, target] of [
      ['email', b.email],
      ['phone', b.phone_number],
    ]) {
      const destination = { [kind === 'email' ? 'email' : 'phone_number']: target };
      const sent = await post('auth/send-' + kind + '-otp', 202, destination);
      assert.ok(!JSON.stringify(sent).includes(deliveries.get(target)));
      const { proof } = await post('auth/verify-' + kind + '-otp', 200, {
        ...destination,
        code: deliveries.get(target),
      });
      b[kind + 'Proof'] = proof;
    }
    await post('auth/register', 201, b);
    return post('auth/login', 200, { identifier: b.username, password: b.password });
  }
  return {
    settings,
    deliveries,
    url,
    call,
    post,
    get,
    register,
    store: service.store,
    restart: async () => {
      await service.close();
      await start();
    },
  };
}

test('production config requires durable storage and independent keys', () => {
  assert.throws(() => config({}));
  const k = key();
  assert.throws(() => config({ DB_PATH: 'db.sqlite', JWT_ACCESS_SECRET: k, LOOKUP_KEY: k, DATA_KEY: key() }));
  assert.throws(() =>
    config({ DB_PATH: ':memory:', JWT_ACCESS_SECRET: k, LOOKUP_KEY: key(), DATA_KEY: key() }),
  );
});

test('account verification, refresh rotation and revocation survive restart', async (t) => {
  const { post, get, register, restart, store, settings } = await fixture(t);
  await post('auth/register', 400, credentials(1));
  await post('auth/register', 403, { ...credentials(1), role: 'admin' });
  const a = await register(1);
  assert.equal(a.role, 'passenger');
  const row = store.get('SELECT * FROM users');
  assert.ok(!JSON.stringify(row).includes('tester1'));
  assert.ok(!row.profile.includes('Demo Tester'));
  assert.throws(() => store.read(row.profile, 'wrong-context'));
  assert.throws(() => createService({ ...settings, data: randomBytes(32) }));
  await restart();
  assert.equal((await get('users/me', 200, a.accessToken)).email, credentials(1).email);
  const b = await post('auth/refresh', 200, { refreshToken: a.refreshToken });
  await post('auth/refresh', 401, { refreshToken: a.refreshToken });
  await get('users/addresses', 401, a.accessToken);
  const sessions = await get('auth/sessions', 200, b.accessToken);
  assert.equal(sessions.length, 1);
  assert.ok(!JSON.stringify(sessions).includes('refresh'));
  await post('auth/logout', 200, {}, b.accessToken);
  await get('users/me', 401, b.accessToken);
  await post('auth/refresh', 401, { refreshToken: b.refreshToken });
});

test('codes expire, are purpose bound and cannot be replayed', async (t) => {
  const { post, register, deliveries, store } = await fixture(t);
  const a = await register(1);
  const destination = a.user.email;
  await post('auth/send-login-otp', 202, { destination });
  await post('auth/send-login-otp', 429, { destination });
  const body = { destination, code: deliveries.get(destination) };
  await post('auth/verify-reset-otp', 401, body);
  await post('auth/verify-login-otp', 200, body);
  await post('auth/verify-login-otp', 401, body);
  await post('auth/send-sms-otp', 202, { phone_number: a.user.phone_number });
  store.run('UPDATE challenges SET expires=0');
  await post('auth/verify-sms-otp', 401, {
    phone_number: a.user.phone_number,
    code: deliveries.get(a.user.phone_number),
  });
});
test('recovery revokes every device and invalidates the reset proof', async (t) => {
  const { post, get, register, deliveries } = await fixture(t);
  const a = await register(1);
  const email = a.user.email;
  await post('auth/forgot-password', 202, { email });
  const { proof } = await post('auth/verify-reset-otp', 200, { email, code: deliveries.get(email) });
  const change = { email, proof, new_password: 'a new test password' };
  await post('auth/reset-password', 200, change);
  await post('auth/reset-password', 401, change);
  await get('users/me', 401, a.accessToken);
  await post('auth/login', 401, { identifier: email, password: credentials(1).password });
  await post('auth/login', 200, { identifier: email, password: change.new_password });
});
test('addresses and recent stops belong only to the authenticated passenger', async (t) => {
  const { post, get, call, register, store } = await fixture(t);
  const a = await register(1),
    b = await register(2);
  const body = {
    full_name: "A. O'Neil",
    phone_number: a.user.phone_number,
    division_id: 1,
    district_id: 1,
    area: 'ফার্মগেট',
    road_or_village: 'Example Road',
    is_default: true,
    user_id: b.userId,
  };
  await post('users/addresses', 400, { ...body, district_id: '1abc' }, a.accessToken);
  const { address } = await post('users/addresses', 201, body, a.accessToken);
  assert.equal(address.user_id, a.userId);
  assert.equal(address.full_name, body.full_name);
  assert.ok(!store.get('SELECT payload FROM addresses').payload.includes(body.road_or_village));
  const route = 'users/addresses/' + address.id;
  await get(route, 404, b.accessToken);
  await call('DELETE', route, 404, undefined, b.accessToken);
  await call('PUT', route + '/default', 404, {}, b.accessToken);
  await call('PUT', route, 404, body, b.accessToken);
  await post('users/addresses', 201, body, a.accessToken);
  assert.equal((await get('users/addresses', 200, a.accessToken)).filter((i) => i.is_default).length, 1);
  await post('locations/select', 200, { location_id: 1 }, a.accessToken);
  assert.deepEqual(await get('locations/recent', 200, b.accessToken), []);
  assert.equal((await get('locations/recent', 200, a.accessToken)).length, 1);
  assert.equal((await get('locations/search?q=Farmgate', 200)).results[0].id, 1);
});
test('seat holds are atomic, charged from trip fare and idempotent', async (t) => {
  const { post, register, store } = await fixture(t);
  const a = await register(1),
    b = await register(2);
  store.run("INSERT INTO trips VALUES('trip',?,'bus','A','[\"start\",\"end\"]',4500,40,'running')", b.userId);
  const body = {
    trip_id: 'trip',
    board_stop_id: 'start',
    exit_stop_id: 'end',
    seat_count: 1,
    selected_seats: ['A1'],
  };
  const header = { 'Idempotency-Key': randomUUID() };
  const booking = await post('bookings', 201, body, a.accessToken, header);
  assert.equal(booking.totalFare, 45);
  assert.deepEqual(await post('bookings', 201, body, a.accessToken, header), booking);
  await post(
    'bookings',
    409,
    { ...body, seat_count: 2, selected_seats: ['A2', 'A1'] },
    b.accessToken,
    header,
  );
  assert.equal(store.get('SELECT COUNT(*) n FROM seats').n, 1);
  await post('payments/bkash/create', 404, { booking_id: booking.bookingId }, b.accessToken);
  await post('payments/bkash/callback', 503, { status: 'Successful', booking_id: booking.bookingId });
  assert.equal(store.get('SELECT status FROM bookings').status, 'pending');
});
test('operator roles and assigned trips scope driver records and live GPS', async (t) => {
  const { post, get, register, store, url } = await fixture(t);
  const a = await register(1),
    b = await register(2);
  await post('admin/locations', 401, {});
  await post('admin/locations', 403, {}, a.accessToken);
  await get('public/verify-document/example', 404);
  await get('driver/documents', 403, a.accessToken);
  store.run("UPDATE users SET role='driver' WHERE id=?", a.userId);
  store.run("INSERT INTO trips VALUES('trip',?,'bus','A','[]',4500,40,'running')", a.userId);
  await get('driver/vehicles/other/documents', 403, a.accessToken);
  const record = await post(
    'driver/vehicles/bus/documents',
    201,
    { document_type: 'permit', document_number: 'example9999' },
    a.accessToken,
  );
  assert.equal(record.document.document_number, '****9999');
  const socket = io(url(), {
    auth: { token: a.accessToken },
    transports: ['websocket'],
    reconnection: false,
  });
  t.after(() => socket.close());
  const signal = AbortSignal.timeout(5000);
  await once(socket, 'connect', { signal });
  socket.emit('passenger_track_bus', { bus_id: 'bus' });
  const received = once(socket, 'bus_location_broadcast', { signal });
  socket.emit('driver_location_update', {
    trip_id: 'trip',
    bus_id: 'bus',
    latitude: 23.7,
    longitude: 90.3,
    speed_kmh: 25,
    bearing: 90,
  });
  assert.equal((await received)[0].bus_id, 'bus');
  assert.equal((await get('buses/live', 200, b.accessToken))[0].routeNumber, 'A');
  store.run("UPDATE trips SET status='ended'");
  assert.deepEqual(await get('buses/live', 200), []);
});
test('missing providers, blocked origins and malformed data fail safely', async (t) => {
  const { post, get, settings } = await fixture(t);
  settings.deliver = null;
  await post('auth/forgot-password', 503, { email: credentials(1).email });
  await post('auth/login', 403, {}, null, { Origin: 'https://blocked.invalid' });
  await post('auth/login', 413, { payload: 'x'.repeat(70000) });
  await get('weather', 503);
  await get('locations/search?q=' + 'x'.repeat(100), 400);
});
test('verification attempts are capped and sessions can be revoked across devices', async (t) => {
  const { post, get, register, deliveries } = await fixture(t);
  const a = await register(1);
  const b = await post('auth/login', 200, { identifier: a.user.email, password: credentials(1).password });
  const destination = a.user.phone_number;
  await post('auth/send-login-otp', 202, { destination });
  const actual = deliveries.get(destination);
  const wrong = actual === '000000' ? '000001' : '000000';
  for (let i = 0; i < 5; i++) await post('auth/verify-login-otp', 401, { destination, code: wrong });
  await post('auth/verify-login-otp', 401, { destination, code: actual });
  await post('auth/logout-all-devices', 200, {}, a.accessToken);
  await get('users/me', 401, b.accessToken);
  await post('auth/refresh', 401, { refreshToken: b.refreshToken });
});

test('passenger privacy actions reauthenticate, isolate accounts and revoke every session on deletion', async (t) => {
  const { register, post, get, store } = await fixture(t);
  const a = await register(1);
  const b = await register(2);
  const proof = { password: credentials(1).password };
  const confirmation = { ...proof, confirmation: 'DELETE' };
  const other = await post('auth/login', 200, { identifier: a.user.email, ...proof });
  await post(
    'users/addresses',
    201,
    {
      full_name: 'Private Passenger',
      phone_number: a.user.phone_number,
      division_id: 1,
      district_id: 1,
      area: 'ফার্মগেট',
      road_or_village: 'Example Road',
      is_default: true,
    },
    a.accessToken,
  );
  await post('locations/select', 200, { location_id: 1 }, a.accessToken);
  store.run("INSERT INTO trips VALUES('trip',?,'bus','A','[\"start\",\"end\"]',4500,40,'running')", b.userId);
  await post(
    'bookings',
    201,
    {
      trip_id: 'trip',
      board_stop_id: 'start',
      exit_stop_id: 'end',
      seat_count: 1,
      selected_seats: ['A1'],
    },
    a.accessToken,
    { 'Idempotency-Key': randomUUID() },
  );
  await post('users/me/export', 401, proof);
  await post('users/me/export', 403, proof, b.accessToken);
  await post('users/me/export', 400, { ...proof, user_id: b.userId }, a.accessToken);
  const data = await post('users/me/export', 200, proof, a.accessToken);
  assert.equal(data.profile.id, a.userId);
  assert.equal(data.addresses[0].area, 'ফার্মগেট');
  assert.equal(data.recent[0].location, 1);
  assert.equal(data.bookings[0].amount, 4500);
  for (const value of [a.accessToken, a.refreshToken, proof.password, b.userId, 'password', 'session_id'])
    assert.ok(!JSON.stringify(data).includes(value));
  await post('users/me/delete', 400, proof, a.accessToken);
  await post('users/me/delete', 403, { ...confirmation, password: credentials(2).password }, a.accessToken);
  await post('users/me/delete', 400, { ...confirmation, user_id: b.userId }, a.accessToken);
  store.run("UPDATE bookings SET status='confirmed'");
  await post('users/me/delete', 409, confirmation, a.accessToken);
  assert.equal(store.get('SELECT count(*) n FROM seats').n, 1);
  store.run("UPDATE bookings SET status='pending'");
  await post('users/me/delete', 200, confirmation, a.accessToken);
  for (const table of ['addresses', 'recent', 'seats', 'bookings'])
    assert.equal(store.get('SELECT count(*) n FROM ' + table).n, 0);
  await get('users/me', 401, a.accessToken);
  await get('users/me', 401, other.accessToken);
  await post('auth/refresh', 401, { refreshToken: a.refreshToken });
  await get('users/me', 200, b.accessToken);
  store.run("UPDATE users SET role='driver' WHERE id=?", b.userId);
  await post('users/me/delete', 403, { ...confirmation, password: credentials(2).password }, b.accessToken);
});

test('operator provisioning revokes prior access and enforces trip transitions', async (t) => {
  const { operate } = require('../scripts/operator');
  const { register, get, post, store } = await fixture(t);
  const a = await register(1);
  const b = await register(2);
  const trip = ['schedule', 'trip-1', a.userId, 'bus-1', 'Test route', '4500', '40', 'stop-1,stop-2'];
  assert.throws(() => operate(store, trip));
  operate(store, ['role', a.userId, 'driver']);
  await get('users/me', 401, a.accessToken);
  await post('auth/refresh', 401, { refreshToken: a.refreshToken });
  const fresh = await post('auth/login', 200, {
    identifier: a.user.email,
    password: credentials(1).password,
  });
  assert.equal(fresh.role, 'driver');
  assert.throws(() => operate(store, [...trip.slice(0, -1), 'stop-1,stop-1']));
  operate(store, trip);
  assert.throws(() => operate(store, ['end', 'trip-1']));
  operate(store, ['start', 'trip-1']);
  assert.throws(() => operate(store, ['role', a.userId, 'passenger']));
  await post(
    'bookings',
    201,
    {
      trip_id: 'trip-1',
      board_stop_id: 'stop-1',
      exit_stop_id: 'stop-2',
      seat_count: 1,
      selected_seats: ['A1'],
    },
    b.accessToken,
    { 'Idempotency-Key': randomUUID() },
  );
  operate(store, ['end', 'trip-1']);
  assert.equal(store.get('SELECT status FROM bookings').status, 'expired');
  assert.equal(store.get('SELECT count(*) n FROM seats').n, 0);
  operate(store, ['role', a.userId, 'passenger']);
  await get('users/me', 401, fresh.accessToken);
});
