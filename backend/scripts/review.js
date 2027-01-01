'use strict';
const { DatabaseSync } = require('node:sqlite');
const db = new DatabaseSync(process.env.DB_PATH, { readOnly: true });
const events = db
  .prepare(
    `SELECT severity,event,count(*) AS total FROM audit WHERE at>=?
  GROUP BY severity,event ORDER BY total DESC`,
  )
  .all(Date.now() - 86400000);
console.table(events);
db.close();
