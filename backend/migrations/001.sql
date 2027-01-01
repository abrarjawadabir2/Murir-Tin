CREATE TABLE metadata(key TEXT PRIMARY KEY, value TEXT NOT NULL) STRICT;
CREATE TABLE users(
  id TEXT PRIMARY KEY, username TEXT NOT NULL UNIQUE, phone TEXT NOT NULL UNIQUE,
  email TEXT NOT NULL UNIQUE, profile TEXT NOT NULL, password TEXT NOT NULL,
  role TEXT NOT NULL DEFAULT 'passenger' CHECK(role IN ('passenger','driver','admin')),
  active INTEGER NOT NULL DEFAULT 1, revision INTEGER NOT NULL DEFAULT 0
) STRICT;
CREATE TABLE sessions(
  id TEXT PRIMARY KEY, user_id TEXT NOT NULL REFERENCES users ON DELETE CASCADE,
  refresh TEXT NOT NULL UNIQUE, expires INTEGER NOT NULL, created INTEGER NOT NULL
) STRICT;
CREATE INDEX user_sessions ON sessions(user_id);
CREATE INDEX session_expiry ON sessions(expires);
CREATE TABLE challenges(
  target TEXT NOT NULL, purpose TEXT NOT NULL, digest TEXT NOT NULL, expires INTEGER NOT NULL,
  attempts INTEGER NOT NULL DEFAULT 0, issued INTEGER NOT NULL, PRIMARY KEY(target,purpose)
) STRICT;
CREATE TABLE proofs(
  digest TEXT PRIMARY KEY, target TEXT NOT NULL, purpose TEXT NOT NULL, expires INTEGER NOT NULL,
  UNIQUE(target,purpose)
) STRICT;
CREATE TABLE limits(bucket TEXT PRIMARY KEY, attempts INTEGER NOT NULL, expires INTEGER NOT NULL) STRICT;
CREATE TABLE addresses(
  id TEXT PRIMARY KEY, user_id TEXT NOT NULL REFERENCES users ON DELETE CASCADE,
  payload TEXT NOT NULL, is_default INTEGER NOT NULL, created TEXT NOT NULL, updated TEXT NOT NULL
) STRICT;
CREATE INDEX address_owner ON addresses(user_id);
CREATE UNIQUE INDEX one_default ON addresses(user_id) WHERE is_default=1;
CREATE TABLE recent(user_id TEXT NOT NULL REFERENCES users ON DELETE CASCADE,
  location INTEGER NOT NULL, selected INTEGER NOT NULL, PRIMARY KEY(user_id,location)) STRICT;
CREATE TABLE locations(id INTEGER PRIMARY KEY AUTOINCREMENT, payload TEXT NOT NULL) STRICT;
CREATE TABLE aliases(id INTEGER PRIMARY KEY AUTOINCREMENT, location_id INTEGER NOT NULL REFERENCES locations ON DELETE CASCADE,
  alias_name TEXT NOT NULL) STRICT;
CREATE TABLE trips(id TEXT PRIMARY KEY, driver TEXT NOT NULL REFERENCES users, bus TEXT NOT NULL,
  route TEXT NOT NULL, stops TEXT NOT NULL, fare INTEGER NOT NULL CHECK(fare>0),
  capacity INTEGER NOT NULL CHECK(capacity BETWEEN 1 AND 100), status TEXT NOT NULL CHECK(status IN ('scheduled','running','ended'))) STRICT;
CREATE UNIQUE INDEX one_live_bus ON trips(bus) WHERE status='running';
CREATE TABLE bookings(id TEXT PRIMARY KEY, passenger TEXT NOT NULL REFERENCES users, trip TEXT NOT NULL REFERENCES trips,
  request_key TEXT NOT NULL, details TEXT NOT NULL, amount INTEGER NOT NULL, expires INTEGER NOT NULL,
  status TEXT NOT NULL CHECK(status IN ('pending','confirmed','expired')), UNIQUE(passenger,request_key)) STRICT;
CREATE TABLE seats(trip TEXT NOT NULL REFERENCES trips, seat INTEGER NOT NULL, booking TEXT NOT NULL REFERENCES bookings,
  PRIMARY KEY(trip,seat)) STRICT;
CREATE TABLE documents(id INTEGER PRIMARY KEY AUTOINCREMENT, owner TEXT NOT NULL REFERENCES users,
  kind TEXT NOT NULL, resource TEXT NOT NULL, payload TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'pending',
  reason TEXT, updated INTEGER NOT NULL) STRICT;
CREATE INDEX doc_owner ON documents(owner,kind,resource);
CREATE TABLE audit(id INTEGER PRIMARY KEY, at INTEGER NOT NULL, actor TEXT, event TEXT NOT NULL, severity TEXT NOT NULL) STRICT;
CREATE INDEX audit_time ON audit(at);
PRAGMA user_version=1;
