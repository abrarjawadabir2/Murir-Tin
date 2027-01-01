'use strict';
const { z } = require('zod');
const { coordinates } = require('./transit');
const { deny } = require('../lib/auth');
const text = z
  .string()
  .trim()
  .min(1)
  .max(120)
  .regex(/^[^<>\p{Cc}]*$/u);
const location = coordinates.extend({
  official_name: text,
  bangla_name: text.optional(),
  english_name: text.optional(),
  common_name: text.optional(),
  area: text,
  division_id: z.int().positive(),
  district_id: z.int().positive(),
  upazila: text.optional(),
  thana: text.optional(),
  location_type: text,
  popularity_score: z.int().min(0).max(100).default(0),
});
const select = 'SELECT id,payload FROM locations';
const decode = (row) => ({ ...JSON.parse(row.payload), id: row.id });
function levenshteinDistance(s, t) {
  if (!s || !t) return 99;
  const d = [];
  const n = s.length;
  const m = t.length;
  if (n === 0) return m;
  if (m === 0) return n;
  for (let i = 0; i <= n; i++) d[i] = [i];
  for (let j = 0; j <= m; j++) d[0][j] = j;
  for (let i = 1; i <= n; i++) {
    for (let j = 1; j <= m; j++) {
      const cost = s.charAt(i - 1) === t.charAt(j - 1) ? 0 : 1;
      d[i][j] = Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + cost);
    }
  }
  return d[n][m];
}
function mountPlaces(app, { get, all, run, transaction }, { auth }, settings) {
  app.get(['/api/locations/search', '/api/locations/suggestions', '/api/locations/popular'], (req, res) => {
    const q = z.string().trim().max(80).default('').parse(req.query.q).toLowerCase();
    const { division, district } = req.query;
    const matches = all(select)
      .map(decode)
      .filter(
        (l) =>
          (!division || String(l.division_id) === division || l.area === division) &&
          (!district || String(l.district_id) === district || l.area === district),
      )
      .sort((a, b) => b.popularity_score - a.popularity_score);
    let results = matches.filter((l) =>
      [l.official_name, l.bangla_name, l.english_name, l.common_name, l.area].some((v) =>
        v?.toLowerCase().includes(q),
      ),
    );
    if (req.path.endsWith('popular')) return res.json(results.slice(0, 6));
    if (req.path.endsWith('suggestions')) return res.json({ suggestions: q ? results.slice(0, 5) : [] });
    let correction = null;
    if (!results.length && q.length >= 3) {
      const aliases = all('SELECT * FROM aliases ORDER BY id LIMIT 500');
      const alias =
        aliases.find((a) => a.alias_name.toLowerCase() === q) ||
        aliases.find(
          (a) =>
            Math.abs(a.alias_name.length - q.length) <= 2 &&
            levenshteinDistance(a.alias_name.toLowerCase(), q) <= 2,
        );
      results = matches.filter((l) => l.id === alias?.location_id);
      correction = results[0]?.official_name ?? null;
    }
    res.json({
      q,
      results: results.slice(0, 50),
      typo_corrected: !!correction,
      did_you_mean: correction,
      google_fallback_eligible: false,
      is_short: q.length < 3,
    });
  });
  app.get('/api/locations/recent', auth, (req, res) => {
    res.json(
      all(
        'SELECT id,payload FROM recent JOIN locations ON location=id WHERE user_id=? ORDER BY selected DESC LIMIT 5',
        req.user.id,
      ).map(decode),
    );
  });
  app.post('/api/locations/select', auth, (req, res) => {
    const id = z.int().positive().parse(req.body.location_id);
    if (!get('SELECT id FROM locations WHERE id=?', id)) deny(404);
    transaction(() => {
      run('INSERT OR REPLACE INTO recent VALUES(?,?,?)', req.user.id, id, Date.now());
      run(
        'DELETE FROM recent WHERE rowid IN (SELECT rowid FROM recent WHERE user_id=? ORDER BY selected DESC,rowid DESC LIMIT -1 OFFSET 5)',
        req.user.id,
      );
    });
    res.json({ success: true });
  });
  const insert = (value) => {
    const item = { ...location.parse(value), source: 'admin' };
    return {
      ...item,
      id: run('INSERT INTO locations(payload) VALUES(?)', JSON.stringify(item)).lastInsertRowid,
    };
  };
  app.post('/api/admin/locations', (req, res) => res.status(201).json(insert(req.body)));
  app.post('/api/admin/locations/import', (req, res) => {
    const rows = z.array(location).min(1).max(100).parse(req.body);
    transaction(() => rows.forEach(insert));
    res.status(201).json({ count: rows.length });
  });
  app.post('/api/admin/locations/aliases', (req, res) => {
    const alias = z.object({ location_id: z.int().positive(), alias_name: text }).parse(req.body);
    if (!get('SELECT id FROM locations WHERE id=?', alias.location_id)) deny(404);
    const id = run(
      'INSERT INTO aliases(location_id,alias_name) VALUES(?,?)',
      alias.location_id,
      alias.alias_name,
    ).lastInsertRowid;
    res.status(201).json({ ...alias, id });
  });
  app.put('/api/admin/locations/:id', (req, res) => {
    const row = get(select + ' WHERE id=?', req.params.id);
    if (!row) deny(404);
    const item = { ...location.parse({ ...decode(row), ...req.body }), source: 'admin' };
    run('UPDATE locations SET payload=? WHERE id=?', JSON.stringify(item), row.id);
    res.json({ ...item, id: row.id });
  });
  app.delete('/api/admin/locations/:id', (req, res) => {
    if (!run('DELETE FROM locations WHERE id=?', req.params.id).changes) deny(404);
    res.json({ success: true });
  });
  app.get(
    ['/api/google/places/details', '/api/google/places/autocomplete', '/api/locations/google-search'],
    () => deny(503),
  );
  app.get('/api/emergency/contacts', (req, res) =>
    res.json([
      { id: 1, service_name: 'National Emergency Helpline', phone_number: '999', category: 'national' },
    ]),
  );
  const cache = new Map();
  app.get(['/api/weather', '/api/weather/current'], async (req, res) => {
    const lat = z.coerce
      .number()
      .min(-90)
      .max(90)
      .parse(req.query.lat ?? 23.81)
      .toFixed(2);
    const lon = z.coerce
      .number()
      .min(-180)
      .max(180)
      .parse(req.query.lon ?? 90.41)
      .toFixed(2);
    if (!settings.weatherKey) deny(503);
    const key = lat + ':' + lon;
    if (cache.get(key)?.until > Date.now()) return res.json(cache.get(key).value);
    const params = new URLSearchParams({ lat, lon, units: 'metric', appid: settings.weatherKey });
    try {
      const result = await fetch('https://api.openweathermap.org/data/2.5/weather?' + params, {
        signal: AbortSignal.timeout(5000),
        redirect: 'error',
      });
      if (!result.ok) deny(503);
      const { main, weather, name } = await result.json();
      if (!Number.isFinite(main?.temp) || !Array.isArray(weather)) deny(503);
      const value = { main, weather, name };
      if (cache.size >= 128) cache.delete(cache.keys().next().value);
      cache.set(key, { value, until: Date.now() + 300000 });
      res.json(value);
    } catch {
      deny(503);
    }
  });
}
module.exports = { mountPlaces };
