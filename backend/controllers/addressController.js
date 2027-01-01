'use strict';
const { randomUUID } = require('node:crypto');
const { deny } = require('../lib/auth');

module.exports = function addresses({ get, all, run, read, seal, transaction, audit }) {
  function owned(id, user) {
    return get('SELECT * FROM addresses WHERE id=? AND user_id=?', id, user) || deny(404);
  }
  function decode(row) {
    const { payload, is_default, ...fields } = row;
    return { ...read(payload, row.user_id + ':' + row.id), ...fields, is_default: !!is_default };
  }
  function resetDefault(user) {
    run('UPDATE addresses SET is_default=0 WHERE user_id=? AND is_default=1', user);
  }
  function save(req, res) {
    const id = req.params.id || randomUUID();
    const user = req.user.id;
    const { is_default, ...details } = req.sanitizedBody;
    const now = new Date().toISOString();
    const address = transaction(() => {
      if (req.params.id) owned(id, user);
      else if (get('SELECT count(*) n FROM addresses WHERE user_id=?', user).n >= 100) deny(409);
      if (is_default) resetDefault(user);
      const payload = seal(details, user + ':' + id);
      if (req.params.id)
        run(
          'UPDATE addresses SET payload=?,is_default=?,updated=? WHERE id=? AND user_id=?',
          payload,
          +is_default,
          now,
          id,
          user,
        );
      else run('INSERT INTO addresses VALUES(?,?,?,?,?,?)', id, user, payload, +is_default, now, now);
      audit(user, 'address.saved');
      return decode(owned(id, user));
    });
    res.status(req.params.id ? 200 : 201).json({ message: 'Address saved.', address });
  }
  return {
    save,
    list(req, res) {
      res.json(
        all('SELECT * FROM addresses WHERE user_id=? ORDER BY is_default DESC,created DESC', req.user.id).map(
          decode,
        ),
      );
    },
    one(req, res) {
      res.json(decode(owned(req.params.id, req.user.id)));
    },
    remove(req, res) {
      if (!run('DELETE FROM addresses WHERE id=? AND user_id=?', req.params.id, req.user.id).changes)
        deny(404);
      audit(req.user.id, 'address.removed');
      res.json({ message: 'Address deleted.' });
    },
    setDefault(req, res) {
      const user = req.user.id;
      const address = transaction(() => {
        owned(req.params.id, user);
        resetDefault(user);
        run(
          'UPDATE addresses SET is_default=1,updated=? WHERE id=? AND user_id=?',
          new Date().toISOString(),
          req.params.id,
          user,
        );
        return decode(owned(req.params.id, user));
      });
      res.json({ message: 'Default updated.', address });
    },
  };
};
