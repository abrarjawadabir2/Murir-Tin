'use strict';
const { z } = require('zod');
const crypto = require('node:crypto');
const { promisify } = require('node:util');
const jwt = require('jsonwebtoken');
const derive = promisify(crypto.argon2);
const random = () => crypto.randomBytes(32).toString('base64url');
const minute = 60000;
const phone = z.string().regex(/^\+8801[3-9]\d{8}$/);
const email = z.email().max(254);
const name = z
  .string()
  .trim()
  .min(2)
  .max(150)
  .regex(/^[^<>\p{Cc}]+$/u);
const username = z
  .string()
  .regex(/^[a-z0-9_.]{4,30}$/)
  .refine((s) => !/^(admin|root|support|driver|murirtin|01[0-9]{9})$/.test(s));
const password = z.string().min(12).max(128);
const proof = z.string().length(43);
const normalize = (value) =>
  z
    .string()
    .trim()
    .toLowerCase()
    .max(254)
    .parse(value)
    .replace(/^01(\d{9})$/, '+8801$1');
const targetOf = (body) =>
  z.union([email, phone]).parse(normalize(body.destination ?? body.email ?? body.phone_number));
const deny = (status = 401) => {
  throw Object.assign(Error('Request rejected'), { httpStatus: status });
};

async function derivePassword(value, salt) {
  return derive('argon2id', {
    message: Buffer.from(value),
    nonce: salt,
    parallelism: 1,
    tagLength: 32,
    memory: 19456,
    passes: 2,
  });
}
async function hashPassword(value) {
  const salt = crypto.randomBytes(16);
  const digest = await derivePassword(value, salt);
  return ['v1', salt.toString('hex'), digest.toString('hex')].join('.');
}
async function verifyPassword(value, saved) {
  const [, salt, digest] = saved?.split('.') ?? [];
  const output = await derivePassword(value, salt ? Buffer.from(salt, 'hex') : crypto.randomBytes(16));
  return !!digest && crypto.timingSafeEqual(output, Buffer.from(digest, 'hex'));
}

function mountAuth(app, store, settings) {
  const { get, all, run, transaction, hash, seal, read, audit } = store;
  const lookup = (target) =>
    get(
      'SELECT * FROM users WHERE (email=? OR phone=? OR username=?) AND active=1',
      hash(target),
      hash(target),
      hash(target),
    );
  const profile = (user) => ({
    id: user.id,
    username: user.username,
    role: user.role,
    ...read(user.profile, user.id),
    email_verified: true,
    phone_verified: true,
    account_status: 'active',
  });
  const audience = 'murir-tin-api';
  const issuer = 'murir-tin';
  function issue(user) {
    const id = crypto.randomUUID();
    const refreshToken = random();
    const now = Date.now();
    run(
      'INSERT INTO sessions VALUES(?,?,?,?,?)',
      id,
      user.id,
      hash(refreshToken),
      now + 7 * 24 * 60 * minute,
      now,
    );
    const accessToken = jwt.sign({ sid: id }, settings.signing, {
      subject: user.id,
      issuer,
      audience,
      algorithm: 'HS256',
      expiresIn: '15m',
    });
    audit(user.id, 'session.created');
    return { accessToken, refreshToken, userId: user.id, role: user.role, user: profile(user) };
  }
  function identify(token) {
    if (typeof token !== 'string' || token.length > 2048) return;
    let claims;
    try {
      claims = jwt.verify(token, settings.signing, { algorithms: ['HS256'], issuer, audience });
    } catch {
      return;
    }
    if (!claims.exp || !claims.sub || !claims.sid) return;
    return get(
      `SELECT u.id,u.role,s.id session_id FROM sessions s JOIN users u ON u.id=s.user_id
      WHERE s.id=? AND u.id=? AND s.expires>? AND u.active=1`,
      claims.sid,
      claims.sub,
      Date.now(),
    );
  }
  function auth(req, res, next) {
    const user = identify(req.headers.authorization?.match(/^Bearer (\S+)$/)?.[1]);
    if (!user) return deny();
    req.user = user;
    next();
  }
  const role =
    (...roles) =>
    (req, res, next) =>
      roles.includes(req.user.role) ? next() : deny(403);
  function limit(key, max, ttl) {
    const now = Date.now();
    const bucket = hash(key);
    run('DELETE FROM limits WHERE bucket=? AND expires<=?', bucket, now);
    const { attempts } = get(
      `INSERT INTO limits VALUES(?,1,?) ON CONFLICT(bucket)
      DO UPDATE SET attempts=attempts+1 RETURNING attempts`,
      bucket,
      now + ttl,
    );
    if (attempts > max) deny(429);
  }
  function send(purpose, channel) {
    return async (req, res) => {
      if (!settings.deliver) deny(503);
      const target = targetOf(req.body);
      if (channel) channel.parse(target);
      limit('send:' + target, 5, 15 * minute);
      const key = hash(target);
      const now = Date.now();
      const old = get('SELECT issued FROM challenges WHERE target=? AND purpose=?', key, purpose);
      if (old && now - old.issued < 30000) deny(429);
      const code = crypto.randomInt(0, 1000000).toString().padStart(6, '0');
      const digest = hash([key, purpose, code].join(':'));
      run(
        'INSERT OR REPLACE INTO challenges VALUES(?,?,?,?,0,?)',
        key,
        purpose,
        digest,
        now + 5 * minute,
        now,
      );
      // Use the same response and delivery path whether an account exists or not.
      try {
        await settings.deliver({ destination: target, purpose, code });
      } catch {
        run('DELETE FROM challenges WHERE target=? AND purpose=? AND digest=?', key, purpose, digest);
        deny(503);
      }
      res.status(202).json({ message: 'Check your email or phone for a code.' });
    };
  }
  function verify(purpose, channel) {
    return (req, res) => {
      const target = targetOf(req.body);
      if (channel) channel.parse(target);
      const code = z
        .string()
        .regex(/^\d{6}$/)
        .parse(req.body.code);
      const key = hash(target);
      const row = get(
        `UPDATE challenges SET attempts=attempts+1 WHERE target=? AND purpose=?
        AND attempts<5 AND expires>? RETURNING digest`,
        key,
        purpose,
        Date.now(),
      );
      if (
        !row ||
        !crypto.timingSafeEqual(Buffer.from(row.digest), Buffer.from(hash([key, purpose, code].join(':'))))
      )
        deny();
      const result = transaction(() => {
        if (
          !run('DELETE FROM challenges WHERE target=? AND purpose=? AND digest=?', key, purpose, row.digest)
            .changes
        )
          deny();
        if (purpose === 'login') {
          const user = lookup(target);
          return user && issue(user);
        }
        if (purpose === 'reset' && !lookup(target)) return;
        const token = random();
        run(
          'INSERT OR REPLACE INTO proofs VALUES(?,?,?,?)',
          hash(token),
          key,
          purpose,
          Date.now() + 10 * minute,
        );
        return { proof: token, message: 'Code accepted.' };
      });
      if (!result) deny();
      res.json(result);
    };
  }
  function consume(target, purpose, token) {
    if (
      !run(
        'DELETE FROM proofs WHERE digest=? AND target=? AND purpose=? AND expires>?',
        hash(proof.parse(token)),
        hash(target),
        purpose,
        Date.now(),
      ).changes
    )
      deny();
  }
  for (const [path, purpose, channel] of [
    ['sms', 'phone', phone],
    ['phone', 'phone', phone],
    ['email', 'email', email],
    ['login', 'login'],
  ]) {
    app.post(`/api/auth/send-${path}-otp`, send(purpose, channel));
    app.post(`/api/auth/verify-${path}-otp`, verify(purpose, channel));
  }
  app.post('/api/auth/forgot-password', send('reset'));
  app.post('/api/auth/verify-reset-otp', verify('reset'));
  app.post('/api/auth/reset-password', async (req, res) => {
    const target = targetOf(req.body);
    proof.parse(req.body.proof);
    const saved = await hashPassword(password.parse(req.body.new_password));
    transaction(() => {
      consume(target, 'reset', req.body.proof);
      const user = lookup(target);
      if (!user) deny();
      run('UPDATE users SET password=?,revision=revision+1 WHERE id=?', saved, user.id);
      run('DELETE FROM sessions WHERE user_id=?', user.id);
      for (const key of [user.email, user.phone]) {
        run('DELETE FROM challenges WHERE target=?', key);
        run('DELETE FROM proofs WHERE target=?', key);
      }
      audit(user.id, 'password.reset');
    });
    res.json({ message: 'Password changed. Sign in again.' });
  });
  app.post('/api/auth/register', async (req, res) => {
    const b = req.body;
    const handle = username.parse(normalize(b.username));
    const details = {
      phone_number: phone.parse(normalize(b.phone_number)),
      email: email.parse(normalize(b.email)),
      full_name: name.parse(b.full_name),
    };
    if (b.role && b.role !== 'passenger') deny(403);
    proof.parse(b.emailProof);
    proof.parse(b.phoneProof);
    const saved = await hashPassword(password.parse(b.password));
    const id = crypto.randomUUID();
    transaction(() => {
      consume(details.email, 'email', b.emailProof);
      consume(details.phone_number, 'phone', b.phoneProof);
      if (
        get(
          'SELECT id FROM users WHERE username=? OR email=? OR phone=?',
          hash(handle),
          hash(details.email),
          hash(details.phone_number),
        )
      )
        deny(409);
      run(
        'INSERT INTO users(id,username,email,phone,profile,password) VALUES(?,?,?,?,?,?)',
        id,
        hash(handle),
        hash(details.email),
        hash(details.phone_number),
        seal({ ...details, username: handle }, id),
        saved,
      );
      audit(id, 'registered');
    });
    res.status(201).json({ message: 'Registration complete.', userId: id, role: 'passenger' });
  });
  app.post('/api/auth/check-username', (req, res) => {
    const handle = username.parse(normalize(req.body.username));
    res.json({ available: !get('SELECT id FROM users WHERE username=?', hash(handle)) });
  });
  app.post('/api/auth/login', async (req, res) => {
    const identifier = normalize(req.body.identifier);
    const candidate = lookup(identifier);
    limit('login:' + (candidate?.id || identifier), 10, 10 * minute);
    const ok = await verifyPassword(z.string().min(1).max(128).parse(req.body.password), candidate?.password);
    if (!ok) {
      audit(candidate?.id, 'login.failed', 'medium');
      deny();
    }
    res.json(
      transaction(() => {
        const user = lookup(identifier);
        if (user?.id !== candidate.id || user.revision !== candidate.revision) deny();
        return issue(user);
      }),
    );
  });
  app.post('/api/auth/refresh', (req, res) => {
    res.json(
      transaction(() => {
        const row = get(
          'DELETE FROM sessions WHERE refresh=? AND expires>? RETURNING user_id',
          hash(proof.parse(req.body.refreshToken)),
          Date.now(),
        );
        const user = row && get('SELECT * FROM users WHERE id=? AND active=1', row.user_id);
        if (!user) deny();
        return issue(user);
      }),
    );
  });
  app.get('/api/auth/sessions', auth, (req, res) => {
    res.json(
      all(
        'SELECT id,created,expires FROM sessions WHERE user_id=? AND expires>? ORDER BY created DESC',
        req.user.id,
        Date.now(),
      ).map((s) => ({ ...s, current: s.id === req.user.session_id })),
    );
  });
  app.post('/api/auth/logout', auth, (req, res) => {
    run('DELETE FROM sessions WHERE id=?', req.user.session_id);
    res.json({ message: 'Signed out.' });
  });
  app.post('/api/auth/logout-all-devices', auth, (req, res) => {
    run('DELETE FROM sessions WHERE user_id=?', req.user.id);
    res.json({ message: 'All sessions revoked.' });
  });
  app.delete('/api/auth/sessions/:id', auth, (req, res) => {
    if (!run('DELETE FROM sessions WHERE id=? AND user_id=?', req.params.id, req.user.id).changes) deny(404);
    res.json({ message: 'Session revoked.' });
  });
  app.get('/api/users/me', auth, (req, res) =>
    res.json(profile(get('SELECT * FROM users WHERE id=?', req.user.id))),
  );
  for (const [route, field, validator, column] of [
    ['me', 'full_name', name],
    ['username', 'username', username, 'username'],
    ['email', 'email', email, 'email'],
    ['phone', 'phone_number', phone, 'phone'],
  ]) {
    app.put('/api/users/' + route, auth, async (req, res) => {
      const value = validator.parse(column ? normalize(req.body[field]) : req.body[field]);
      const before = get('SELECT * FROM users WHERE id=?', req.user.id);
      const sensitive = column === 'phone' || column === 'email';
      if (sensitive) limit('reauth:' + req.user.id, 5, 10 * minute);
      if (sensitive && !(await verifyPassword(password.parse(req.body.password), before.password))) deny();
      transaction(() => {
        if (!identify(req.headers.authorization.slice(7))) deny();
        const user = get('SELECT * FROM users WHERE id=?', req.user.id);
        const details = read(user.profile, user.id);
        if (sensitive) {
          consume(value, column, req.body.proof);
          for (const key of [user[column], hash(value)]) {
            run('DELETE FROM challenges WHERE target=?', key);
            run('DELETE FROM proofs WHERE target=?', key);
          }
          run('DELETE FROM sessions WHERE user_id=?', user.id);
        }
        if (column) {
          if (get(`SELECT id FROM users WHERE ${column}=? AND id<>?`, hash(value), user.id)) deny(409);
          run(`UPDATE users SET ${column}=? WHERE id=?`, hash(value), user.id);
        }
        run(
          'UPDATE users SET profile=?,revision=revision+1 WHERE id=?',
          seal({ ...details, [field]: value }, user.id),
          user.id,
        );
        audit(user.id, route + '.updated');
      });
      res.json({ message: 'Profile updated.' });
    });
  }
  function privacyAction(action) {
    return async (req, res) => {
      const id = req.user.id;
      const deleting = action === 'delete';
      const schema = z
        .object({
          password,
          ...(deleting ? { confirmation: z.literal('DELETE') } : {}),
        })
        .strict();
      const input = schema.parse(req.body);
      limit('reauth:' + id, 5, 10 * minute);
      const before = get('SELECT password,revision FROM users WHERE id=?', id);
      if (!(await verifyPassword(input.password, before.password))) deny(403);
      const result = transaction(() => {
        const current = identify(req.headers.authorization.slice(7));
        if (!current || current.role !== 'passenger' || current.id !== id) deny();
        const user = get('SELECT * FROM users WHERE id=?', id);
        if (user.revision !== before.revision) deny(409);
        if (!deleting) {
          const addresses = all('SELECT * FROM addresses WHERE user_id=?', id).map((row) => ({
            ...read(row.payload, id + ':' + row.id),
            id: row.id,
            is_default: !!row.is_default,
            created: row.created,
            updated: row.updated,
          }));
          const recent = all(
            'SELECT location,selected FROM recent WHERE user_id=? ORDER BY selected DESC',
            id,
          );
          const bookings = all(
            'SELECT id,details,amount,status,expires FROM bookings WHERE passenger=?',
            id,
          ).map(({ details, ...row }) => ({
            ...row,
            ...read(details, row.id),
            status: row.status === 'pending' && row.expires <= Date.now() ? 'expired' : row.status,
          }));
          audit(id, 'passenger.exported');
          return { profile: profile(user), addresses, recent, bookings };
        }
        // Financial records and operator records need a separate review before erasure.
        if (
          get("SELECT 1 FROM bookings WHERE passenger=? AND status='confirmed'", id) ||
          get('SELECT 1 FROM trips WHERE driver=?', id) ||
          get('SELECT 1 FROM documents WHERE owner=?', id)
        )
          deny(409);
        run('DELETE FROM seats WHERE booking IN (SELECT id FROM bookings WHERE passenger=?)', id);
        run('DELETE FROM bookings WHERE passenger=?', id);
        for (const table of ['challenges', 'proofs'])
          run('DELETE FROM ' + table + ' WHERE target IN (?,?)', user.email, user.phone);
        run('DELETE FROM users WHERE id=?', id);
        audit(id, 'passenger.deleted', 'medium');
        return { message: 'Passenger account deleted.' };
      });
      if (!deleting) res.attachment('murir-tin-account.json');
      res.json(result);
    };
  }
  for (const action of ['export', 'delete'])
    app.post('/api/users/me/' + action, auth, role('passenger'), privacyAction(action));
  return { auth, role, identify };
}
module.exports = { mountAuth, deny, name, phone };
