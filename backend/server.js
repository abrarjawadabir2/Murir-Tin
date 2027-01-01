'use strict';
const express = require('express');
const http = require('node:http');
const { Server } = require('socket.io');
const helmet = require('helmet');
const { rateLimit } = require('express-rate-limit');
const { ZodError } = require('zod');
const { config, openStore } = require('./lib/store');
const { mountAuth, deny } = require('./lib/auth');

function createService(settings = config(process.env)) {
  const store = openStore(settings);
  const app = express();
  const server = http.createServer({ requestTimeout: 15000, headersTimeout: 10000 }, app);
  const allowed = (origin) => !origin || settings.origins.includes(origin);
  const io = new Server(server, {
    maxHttpBufferSize: 16384,
    cors: { origin: settings.origins },
    allowRequest: (req, done) => done(null, allowed(req.headers.origin)),
  });
  if (settings.trustLocalProxy) app.set('trust proxy', 'loopback');
  app.disable('x-powered-by');
  app.use(helmet());
  app.use((req, res, next) => {
    res.set('Cache-Control', 'no-store');
    const origin = req.headers.origin;
    if (!allowed(origin)) return deny(403);
    if (origin) {
      res.vary('Origin');
      res.set('Access-Control-Allow-Origin', origin);
      res.set('Access-Control-Allow-Headers', 'Authorization,Content-Type,Idempotency-Key');
      res.set('Access-Control-Allow-Methods', 'GET,POST,PUT,DELETE,OPTIONS');
      if (req.method === 'OPTIONS') return res.sendStatus(204);
    }
    next();
  });
  app.get('/healthz', (req, res) => res.json({ status: 'ok' }));
  app.get('/readyz', (req, res) => {
    store.get('SELECT 1 FROM metadata');
    res.json({ database: true, otp: !!settings.deliver, payments: false });
  });
  const throttle = (limit) =>
    rateLimit({
      limit,
      windowMs: 60000,
      standardHeaders: 'draft-8',
      legacyHeaders: false,
      message: { error: 'Please wait before retrying.' },
    });
  app.use('/api', throttle(180));
  app.use('/api/auth', throttle(40));
  app.use(express.json({ limit: '64kb', inflate: false }));
  app.use((req, res, next) => {
    req.body ??= {};
    next();
  });
  const access = mountAuth(app, store, settings);
  app.use('/api/admin', access.auth, access.role('admin'), (req, res, next) => {
    if (req.method !== 'GET') store.audit(req.user.id, 'admin.write.requested', 'medium');
    next();
  });
  app.use('/api/users/addresses', access.auth, require('./routes/addressRoutes')(store));
  require('./routes/places').mountPlaces(app, store, access, settings);
  require('./routes/documents').mountDocuments(app, store, access);
  const stopTracking = require('./routes/transit').mountTransit(app, io, store, access);
  app.use(() => deny(404));
  const errors = {
    400: 'Check the required fields.',
    401: 'Sign in or verify your details again.',
    403: 'Access denied.',
    404: 'Resource unavailable.',
    409: 'Request conflicts with an existing record.',
    413: 'Request too large.',
    415: 'Unsupported format.',
    429: 'Please wait before retrying.',
    503: 'Service unavailable.',
  };
  app.use((err, req, res, next) => {
    if (res.headersSent) return next(err);
    const status =
      err instanceof ZodError
        ? 400
        : err.httpStatus || ([400, 413, 415].includes(err.status) ? err.status : 500);
    if ([401, 403, 429].includes(status)) {
      try {
        store.audit(req.user?.id, 'request.' + status, status === 403 ? 'high' : 'medium');
      } catch {
        console.error('Audit store unavailable');
      }
    }
    if (status === 500) console.error('Unexpected request failure', err.name);
    res.status(status).json({ error: errors[status] || 'Unexpected server error.' });
  });
  function clean() {
    const now = Date.now();
    for (const table of ['sessions', 'proofs', 'limits', 'challenges'])
      store.run('DELETE FROM ' + table + ' WHERE expires<=?', now);
    store.run('DELETE FROM audit WHERE at<?', now - 30 * 86400000);
  }
  clean();
  const cleanup = setInterval(clean, 60000);
  cleanup.unref();
  async function close() {
    clearInterval(cleanup);
    stopTracking();
    await new Promise((resolve) => io.close(resolve));
    store.db.close();
  }
  return { server, store, close };
}
if (require.main === module) {
  process.umask(0o077);
  const service = createService();
  service.server.listen(Number(process.env.PORT || 3000), '127.0.0.1', () =>
    console.log('Murir Tin API ready on loopback'),
  );
  for (const event of ['SIGINT', 'SIGTERM']) process.once(event, () => service.close());
}
module.exports = { createService };
