'use strict';
// Offline maintenance only. The operating system controls access to the database and its keys.
const { z } = require('zod');
const { config, openStore } = require('../lib/store');
const { statSync } = require('node:fs');

const id = z.string().regex(/^[\w-]{1,80}$/);
const roleChange = z.tuple([z.literal('role'), z.uuid(), z.enum(['passenger', 'driver', 'admin'])]);
const schedule = z.tuple([
  z.literal('schedule'),
  id,
  z.uuid(),
  id,
  z
    .string()
    .trim()
    .min(1)
    .max(80)
    .regex(/^[^<>\p{Cc}]+$/u),
  z.coerce.number().int().min(1).max(10000000),
  z.coerce.number().int().min(1).max(40),
  z
    .string()
    .transform((value) => value.split(','))
    .pipe(
      z
        .array(id)
        .min(2)
        .max(100)
        .refine((stops) => new Set(stops).size === stops.length),
    ),
]);
const transition = z.tuple([z.enum(['start', 'end']), id]);

function operate(store, args) {
  const { get, run, audit, transaction } = store;
  const parsed = z.union([roleChange, schedule, transition]).parse(args);
  const [action, target, account] = parsed;
  return transaction(() => {
    if (action === 'role') {
      const user = get('SELECT * FROM users WHERE id=? AND active=1', target);
      if (!user || user.role === account) throw Error('No change');
      if (get("SELECT id FROM trips WHERE driver=? AND status!='ended'", target))
        throw Error('Active assignment');
      if (
        get(
          "SELECT id FROM bookings WHERE passenger=? AND (status='confirmed' OR (status='pending' AND expires>?))",
          target,
          Date.now(),
        )
      )
        throw Error('Unresolved booking');
      run('UPDATE users SET role=?,revision=revision+1 WHERE id=?', account, target);
      run('DELETE FROM sessions WHERE user_id=?', target);
      for (const table of ['challenges', 'proofs'])
        run('DELETE FROM ' + table + ' WHERE target IN (?,?)', user.email, user.phone);
      audit(target, 'operator.role.' + account, 'high');
      return;
    }
    if (action === 'schedule') {
      const [, , driver, bus, route, fare, capacity, stops] = parsed;
      if (!get("SELECT id FROM users WHERE id=? AND role='driver' AND active=1", driver))
        throw Error('Driver unavailable');
      run(
        "INSERT INTO trips VALUES(?,?,?,?,?,?,?,'scheduled')",
        target,
        driver,
        bus,
        route,
        JSON.stringify(stops),
        fare,
        capacity,
      );
      audit(driver, 'operator.trip.scheduled');
      return;
    }
    const trip = get('SELECT driver,status FROM trips WHERE id=?', target);
    if (!trip || trip.status !== (action === 'start' ? 'scheduled' : 'running'))
      throw Error('Invalid transition');
    if (action === 'start') {
      if (
        !get("SELECT id FROM users WHERE id=? AND role='driver' AND active=1", trip.driver) ||
        get("SELECT id FROM trips WHERE driver=? AND status='running'", trip.driver)
      )
        throw Error('Driver unavailable');
      run("UPDATE trips SET status='running' WHERE id=?", target);
    } else {
      run("UPDATE trips SET status='ended' WHERE id=?", target);
      run("UPDATE bookings SET status='expired' WHERE trip=? AND status='pending'", target);
      run(
        "DELETE FROM seats WHERE trip=? AND booking IN (SELECT id FROM bookings WHERE status='expired')",
        target,
      );
    }
    audit(trip.driver, 'operator.trip.' + action);
  });
}

if (require.main === module) {
  process.umask(0o077);
  let store;
  try {
    const settings = config(process.env);
    const file = statSync(settings.path);
    if (!file.isFile() || !file.size) throw Error('Missing database');
    store = openStore(settings);
    operate(store, process.argv.slice(2));
    console.log('Operation recorded.');
  } catch {
    console.error('Operation rejected. Check configuration, identifiers and current assignments.');
    process.exitCode = 1;
  } finally {
    store?.db.close();
  }
}
module.exports = { operate };
