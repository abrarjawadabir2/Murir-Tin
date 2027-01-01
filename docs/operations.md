# Murir Tin operations

Use synthetic records while validating a build. Keep the app, API and schema changes together.

## Server boundary

Run one Node process on a host with a private persistent volume. SQLite uses WAL, foreign keys and short write transactions. Live positions, socket rooms, IP limits and the weather cache are local to that process. Multiple replicas require shared coordination and a separately tested storage migration.

The API binds to `127.0.0.1:3000` by default. Terminate HTTPS on the same host, forward HTTP and Socket.IO upgrades at `/socket.io/`, and restrict direct access to the service. Have the proxy overwrite forwarded headers with the actual client address. Only then set `TRUST_LOCAL_PROXY=true`. Otherwise the service sees the proxy address and clients share rate limits. Limit connections and request sizes at the edge. Omit sensitive headers, query strings and bodies from logs.

| Variable | Purpose |
| --- | --- |
| `DB_PATH` | Absolute file path in a private directory, outside the checkout and web root |
| `JWT_ACCESS_SECRET` | Independent key for signing access tokens |
| `DATA_KEY` | Key for encrypted payloads |
| `LOOKUP_KEY` | Key for indexes, verification digests, refresh credentials and pseudonymous audit actors |
| `WEB_ORIGINS` | Optional comma-separated list of exact HTTPS browser origins without spaces or trailing slashes |
| `OTP_RELAY_URL` and `OTP_RELAY_TOKEN` | Private authorized message relay. Supply both to enable delivery |
| `OPENWEATHER_API_KEY` | Optional weather lookup. Omit to leave weather unavailable |
| `PORT` | Local port, default 3000 |

Each key takes 32 random bytes in lowercase hexadecimal. Use a secrets manager for deployments. The root `.env.example` contains names only. Never supply the server environment to Gradle.

### Delivery and readiness

- `GET /healthz` checks the process. `GET /readyz` checks database access and reports whether a relay is configured. It does not contact providers.
- The relay receives an HTTPS POST with bearer authorization and JSON fields `destination`, `purpose` and `code`. Destinations are email addresses or normalized Bangladesh phone numbers. Purposes are `email`, `phone`, `login` or `reset`. Preserve leading zeroes in the six-digit code.
- The relay must accept the request within six seconds, return a 2xx status and never redirect. Protect its logs. Test both delivery channels with approved sandbox recipients before onboarding.
- A challenge lasts five minutes, allows five attempts and has a 30-second resend cooldown. The target limit is five sends per 15 minutes. Successful verification creates a single-use proof valid for ten minutes, or a session for login.
- The app registers a passenger with email and phone proofs. Protected requests use a bearer access token. Access expires after 15 minutes. Each successful refresh creates a new session and invalidates the previous pair. An unused refresh credential expires after seven days.

## Provision a test trip

From `backend/`, run maintenance commands only on the trusted server with the same environment as the API. Keep an operator access log outside the service. Obtain the account UUID from its verified registration response or authenticated profile. Independently verify the intended operator and assignment before changing roles. Never grant privileges based on a display name.

```sh
ENV_FILE="$HOME/.murir-tin/server.env"
# Set DRIVER_ID to the verified test account UUID first.
node --env-file="$ENV_FILE" scripts/operator.js role "${DRIVER_ID:?}" driver
node --env-file="$ENV_FILE" scripts/operator.js schedule trip-1 "$DRIVER_ID" bus-1 Demo 4500 40 stop-1,stop-2,stop-3,stop-4,stop-5,stop-6
node --env-file="$ENV_FILE" scripts/operator.js start trip-1
```

The schedule takes the trip ID, driver UUID, bus ID, route label, fare in poisha, capacity and ordered stop IDs. The example is a test fixture for the preview route. Role changes accept `passenger`, `driver` or `admin` and invalidate prior sessions. A driver must sign in again. The tool rejects reassignment during an active or scheduled trip.

Use a separate passenger account for a hold. Each `POST /api/bookings` must include a unique `Idempotency-Key` per intended booking. Retry an uncertain request with the same key and identical body. New requests reclaim expired holds. Seats are reserved for the whole trip, with no segment resale. Confirmed ticket issuance is disabled.

A driver client connects with `auth.token` set to the raw access token. Send `driver_location_update` with `bus_id`, `trip_id`, `latitude`, `longitude`, `speed_kmh` and `bearing` only for an active assignment. Use public fleet identifiers. Reconnect on token renewal. The app reads `GET /api/buses/live`. No driver publisher ships in this Android build.

```sh
node --env-file="$ENV_FILE" scripts/operator.js end trip-1
node --env-file="$ENV_FILE" scripts/review.js
```

Ending a trip expires outstanding holds. Review prints aggregate security event counts for the last 24 hours.

## Migration and recovery

1. Record the prior revision, server configuration, key versions and active data source. Stop writes. Make an encrypted backup using SQLite's backup API or stop the service and snapshot the database directory, including WAL files. Store key backups separately. Rehearse recovery in an isolated environment.
2. A new database initializes from `backend/migrations/001.sql`. Startup checks the schema version, encryption key and lookup key. Never replace a failed database with an empty file. The historical `schema.sql` and `migration.sql` are MySQL reference files. If a legacy service has real users, hold rollout until a separately reviewed import, identity verification and reconciliation are complete.
3. Android Room v1 rows are preserved encrypted with a legacy owner prefix and a zero fetch time. They do not enter authenticated account views. Verify migration on a copy. Never downgrade a migrated installation to an older schema reader or clear user storage as a recovery shortcut.
4. To roll back, stop writes and isolate the failed version. Restore a compatible server revision, database and matching keys in staging. Reconcile newer holds and deletions, invalidate restored sessions and challenges, and verify counts and account isolation before reopening. Use a forward Android fix with a higher version code for already migrated clients.

## Release gate

Run [all checks](../CONTRIBUTING.md), exercise a staging HTTPS deployment and verify the configured origin. Confirm the release version code is unused in the distribution channel. In a protected signing environment only, supply the existing upload key through `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` together. Without them packaging produces unsigned release files.

```sh
./gradlew --no-configuration-cache assembleRelease bundleRelease
```

Verify APK and bundle signatures against the expected certificates, retain checksums and R8 mappings privately, and test an in-place upgrade before distribution. Keep payments, QR issuance, partner verification and push delivery disabled until separate provider approvals and integration tests exist. No workflow in this repository publishes a release.
