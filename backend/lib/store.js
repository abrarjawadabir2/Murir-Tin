'use strict';
const { DatabaseSync } = require('node:sqlite');
const { readFileSync } = require('node:fs');
const { join } = require('node:path');
const crypto = require('node:crypto');
const seed = require('./locations.json');

function config(env) {
  const { DB_PATH: path, JWT_ACCESS_SECRET: signing, DATA_KEY: data, LOOKUP_KEY: lookup } = env;
  const keys = [signing, data, lookup];
  if (
    !path ||
    path === ':memory:' ||
    path.startsWith('file:') ||
    keys.some((k) => !/^[a-f0-9]{64}$/.test(k)) ||
    new Set(keys).size !== keys.length
  ) {
    throw new Error('Configure DB_PATH and three independent 32-byte lowercase hex keys.');
  }
  const origins = (env.WEB_ORIGINS || '').split(',').filter(Boolean);
  const secure = (url) => {
    const u = new URL(url);
    if (u.protocol !== 'https:' || u.username || u.password || u.hash || u.search)
      throw Error('Expected HTTPS URL');
    return u;
  };
  for (const origin of origins) if (secure(origin).origin !== origin) throw Error('Invalid WEB_ORIGINS');
  const relay = env.OTP_RELAY_URL && secure(env.OTP_RELAY_URL);
  if (relay && !env.OTP_RELAY_TOKEN) throw Error('Missing OTP_RELAY_TOKEN');
  return {
    path,
    origins,
    signing: Buffer.from(signing, 'hex'),
    data: Buffer.from(data, 'hex'),
    lookup: Buffer.from(lookup, 'hex'),
    trustLocalProxy: env.TRUST_LOCAL_PROXY === 'true',
    weatherKey: env.OPENWEATHER_API_KEY,
    deliver:
      relay &&
      (async (payload) => {
        const result = await fetch(relay, {
          method: 'POST',
          redirect: 'error',
          signal: AbortSignal.timeout(6000),
          headers: { Authorization: `Bearer ${env.OTP_RELAY_TOKEN}`, 'Content-Type': 'application/json' },
          body: JSON.stringify(payload),
        });
        await result.body?.cancel();
        if (!result.ok) throw Error('Delivery unavailable');
      }),
  };
}

function openStore(settings) {
  const db = new DatabaseSync(settings.path);
  db.exec(
    'PRAGMA foreign_keys=ON; PRAGMA busy_timeout=3000; PRAGMA journal_mode=WAL; PRAGMA secure_delete=ON',
  );
  const get = (sql, ...args) => db.prepare(sql).get(...args);
  const all = (sql, ...args) => db.prepare(sql).all(...args);
  const run = (sql, ...args) => db.prepare(sql).run(...args);
  // Callers do synchronous SQL only. Never hold a write lock during network or password work.
  function transaction(fn) {
    db.exec('BEGIN IMMEDIATE');
    try {
      const value = fn();
      if (value?.then) throw Error('Asynchronous transaction');
      db.exec('COMMIT');
      return value;
    } catch (err) {
      db.exec('ROLLBACK');
      throw err;
    }
  }
  const hash = (value) => crypto.createHmac('sha256', settings.lookup).update(value).digest('hex');
  function seal(value, context) {
    const nonce = crypto.randomBytes(12);
    const cipher = crypto.createCipheriv('aes-256-gcm', settings.data, nonce);
    cipher.setAAD(Buffer.from(context));
    const body = Buffer.concat([cipher.update(JSON.stringify(value)), cipher.final()]);
    return 'v1.' + Buffer.concat([nonce, cipher.getAuthTag(), body]).toString('base64url');
  }
  function read(value, context) {
    if (!value.startsWith('v1.')) throw Error('Unsupported key version');
    const b = Buffer.from(value.slice(3), 'base64url');
    const decoder = crypto.createDecipheriv('aes-256-gcm', settings.data, b.subarray(0, 12));
    decoder.setAAD(Buffer.from(context));
    decoder.setAuthTag(b.subarray(12, 28));
    return JSON.parse(Buffer.concat([decoder.update(b.subarray(28)), decoder.final()]).toString());
  }
  function audit(actor, event, severity = 'info') {
    run(
      'INSERT INTO audit(at,actor,event,severity) VALUES(?,?,?,?)',
      Date.now(),
      actor ? hash(actor) : null,
      event,
      severity,
    );
  }
  try {
    transaction(() => {
      const version = get('PRAGMA user_version').user_version;
      if (!version) {
        db.exec(readFileSync(join(__dirname, '../migrations/001.sql'), 'utf8'));
        run("INSERT INTO metadata VALUES('check',?)", seal(hash('check'), 'metadata'));
        for (const l of seed.locations) run('INSERT INTO locations VALUES(?,?)', l.id, JSON.stringify(l));
        for (const a of seed.location_aliases)
          run('INSERT INTO aliases VALUES(?,?,?)', a.id, a.location_id, a.alias_name);
      } else if (version !== 1) throw Error('Unsupported database version');
      if (read(get("SELECT value FROM metadata WHERE key='check'").value, 'metadata') !== hash('check'))
        throw Error('Lookup key mismatch');
    });
  } catch (err) {
    db.close();
    throw err;
  }
  return { db, run, get, all, read, seal, hash, audit, transaction };
}

module.exports = { config, openStore };
