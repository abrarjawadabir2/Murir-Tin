'use strict';
const { z } = require('zod');
const { deny, name, phone } = require('../lib/auth');
const text = z
  .string()
  .trim()
  .min(1)
  .max(160)
  .regex(/^[^<>\p{Cc}]+$/u);
const date = z.iso.date();
const file = z
  .string()
  .regex(/^https:\/\/[a-zA-Z0-9.-]+\/[\w./-]+\.(jpg|jpeg|png|pdf)$/i)
  .max(500)
  .nullish();
const document = z.object({
  document_type: text,
  document_number: text,
  issuing_authority: text.optional(),
  issue_date: date.optional(),
  expiry_date: date.optional(),
  front_image_url: file,
  back_image_url: file,
  document_image_url: file,
});
const insurance = z.object({
  insurance_company_name: text,
  policy_number: text,
  insurance_type: text.optional(),
  issue_date: date.optional(),
  expiry_date: date,
  document_image_url: file,
});
const conductor = z.object({
  conductor_name: name,
  conductor_phone_number: phone,
  conductor_photo_url: file,
  conductor_nid: text.nullish(),
  conductor_birth_certificate: text.nullish(),
  conductor_address: text.nullish(),
  emergency_contact: text.nullish(),
});
const id = (value) => z.coerce.number().int().positive().parse(value);

function mountDocuments(app, store, { auth, role }) {
  const { run, get, all, read, seal, audit, transaction } = store;
  const driver = [auth, role('driver')];
  const context = (row) => [row.owner, row.kind, row.resource, row.id].join(':');
  function present(row) {
    const { payload, ...meta } = row;
    const data = read(payload, context(row));
    for (const key of [
      'document_number',
      'policy_number',
      'conductor_nid',
      'conductor_birth_certificate',
      'conductor_address',
      'conductor_phone_number',
      'emergency_contact',
    ]) {
      if (data[key]) data[key] = '****' + (data[key].length > 4 ? data[key].slice(-4) : '');
    }
    return { ...meta, ...data, verification_status: row.status };
  }
  for (const [kind, path, schema] of [
    ['driver-documents', 'documents', document],
    ['vehicle-documents', 'vehicles/:vehicle/documents', document],
    ['insurance', 'vehicles/:vehicle/insurance', insurance],
    ['conductors', 'trips/:trip/conductor', conductor],
  ]) {
    const base = '/api/driver/' + path;
    function resource(req) {
      const { vehicle, trip } = req.params;
      if (vehicle || trip) {
        const field = vehicle ? 'bus' : 'id';
        if (
          !get(
            `SELECT id FROM trips WHERE ${field}=? AND driver=? AND status IN ('running','scheduled')`,
            vehicle || trip,
            req.user.id,
          )
        )
          deny(403);
      }
      return vehicle || trip || req.user.id;
    }
    function find(req) {
      return (
        get(
          'SELECT * FROM documents WHERE owner=? AND resource=? AND kind=? AND id=?',
          req.user.id,
          resource(req),
          kind,
          id(req.params.id),
        ) || deny(404)
      );
    }
    const save = (req, res) => {
      const target = resource(req);
      const row = transaction(() => {
        const previous = req.params.id && find(req);
        const details = schema.parse(
          previous ? { ...read(previous.payload, context(previous)), ...req.body } : req.body,
        );
        if (details.expiry_date && details.issue_date && details.expiry_date <= details.issue_date) deny(400);
        const key =
          previous?.id ??
          run(
            "INSERT INTO documents(owner,kind,resource,payload,updated) VALUES(?,?,?,'',?)",
            req.user.id,
            kind,
            target,
            Date.now(),
          ).lastInsertRowid;
        const payload = seal(details, context({ owner: req.user.id, kind, resource: target, id: key }));
        run(
          "UPDATE documents SET payload=?,status='pending',reason=NULL,updated=? WHERE id=?",
          payload,
          Date.now(),
          key,
        );
        audit(req.user.id, 'document.submitted');
        return get('SELECT * FROM documents WHERE id=?', key);
      });
      res
        .status(req.params.id ? 200 : 201)
        .json({ document: present(row), message: 'Submitted for review.' });
    };
    app.post(base, ...driver, save);
    app.put(base + '/:id', ...driver, save);
    app.get(base, ...driver, (req, res) =>
      res.json(
        all(
          'SELECT * FROM documents WHERE owner=? AND resource=? AND kind=? ORDER BY id DESC LIMIT 100',
          req.user.id,
          resource(req),
          kind,
        ).map(present),
      ),
    );
    app.get(base + '/:id', ...driver, (req, res) => res.json(present(find(req))));
    app.delete(base + '/:id', ...driver, (req, res) => {
      run('DELETE FROM documents WHERE id=? AND owner=?', find(req).id, req.user.id);
      audit(req.user.id, 'document.deleted', 'medium');
      res.json({ message: 'Document deleted.' });
    });
    const review = '/api/admin/' + kind;
    app.get(review, (req, res) => {
      audit(req.user.id, 'review.read');
      res.json(
        all(
          'SELECT * FROM documents WHERE kind=? AND id>? ORDER BY id LIMIT 100',
          kind,
          z.coerce
            .number()
            .int()
            .nonnegative()
            .parse(req.query.after ?? 0),
        ).map(present),
      );
    });
    app.put(review + '/:id/status', (req, res) => {
      const status = z.enum(['pending', 'verified', 'rejected']).parse(req.body.status);
      const reason = text.nullish().parse(req.body.rejection_reason);
      if (
        !run(
          'UPDATE documents SET status=?,reason=?,updated=? WHERE id=? AND kind=?',
          status,
          reason ?? null,
          Date.now(),
          id(req.params.id),
          kind,
        ).changes
      )
        deny(404);
      audit(req.user.id, 'review.' + status, 'medium');
      res.json({ message: 'Review recorded.' });
    });
  }
  app.get('/api/driver/trips/:trip/show-documents', ...driver, (req, res) => {
    const trip = get(
      "SELECT id,bus,route FROM trips WHERE id=? AND driver=? AND status='running'",
      req.params.trip,
      req.user.id,
    );
    if (!trip) deny(404);
    const docs = all(
      "SELECT * FROM documents WHERE owner=? AND resource IN (?,?) AND status='verified'",
      req.user.id,
      trip.bus,
      req.user.id,
    )
      .map(present)
      .filter((d) => d.expiry_date && d.expiry_date >= new Date().toISOString().slice(0, 10));
    res.json({ trip, documents: docs, issuer: 'Murir Tin operator review only' });
  });
  app.get('/api/public/verify-document/:verificationToken', () => deny(404));
}
module.exports = { mountDocuments };
