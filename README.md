# Murir Tin

Murir Tin is a Kotlin and Jetpack Compose Android app for bus travel in Bangladesh. The repository also contains its Node.js transit API. You can browse sample routes without an account. A configured server is required for passenger accounts, live positions and seat holds.

**Development build · 1.1.0**
A hold lasts ten minutes. It does not take money or issue a ticket. There is no production payment adapter, boarding validation or emergency dispatch service in this build.

## What works

| Area | Implemented | Still needed for live operation |
| --- | --- | --- |
| Passengers | Registration with verified email and phone, password or code login, recovery, sign-out, saved addresses, export and account deletion | HTTPS API and a delivery relay connected to both channels |
| Travel | Sample route browsing, location search, live bus list and server-priced seat holds | Verified route and fleet records matching the Android stop IDs, plus a driver publisher |
| Operations | Server roles, assigned trips, document metadata and review APIs, local provisioning commands | Operator identity checks, an integrated driver and admin UI, and an authorized document service |
| Payments | A hold receipt and an unavailable state | Merchant sandbox integration, settlement verification, reconciliation and ticket validation |

The Android driver and admin dashboards contain local previews. Use sample information there. An on-screen preview does not submit records to an authority, dispatch help, broadcast GPS or deliver notifications.

## Open in Android Studio

1. Open the repository root. Select JDK 21 as the Gradle JDK. Install Android SDK Platform 36.1 and Build Tools 36.0.0 in SDK Manager.
2. Sync using the included Gradle 9.3.1 wrapper. Run the `app` configuration on Android 7.0 (API 24) or newer. Choose passenger guest access for the offline demo.
3. To connect a server, set `MURIR_API_ORIGIN` in your private `~/.gradle/gradle.properties`. Use the HTTPS origin only, with no path or trailing slash. Rebuild after changing it.

```properties
MURIR_API_ORIGIN=https://transit.example.org
```

Replace the example with your own host. Only this public origin belongs in the app. An unset origin disables API requests. The app ID remains `com.aistudio.bustracker.bdpthr`.

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew connectedDebugAndroidTest
```

The second command needs a running emulator or connected device. The debug APK is in `app/build/outputs/apk/debug/`.

## Start the API locally

Use Node.js 24.12 or newer in the Node 24 line. Tests create temporary databases and inject a test delivery function. They do not send messages.

```sh
cd backend
npm ci --ignore-scripts
npm test
```

From `backend/`, generate local keys once. This creates private files in your home directory and refuses to overwrite the environment file.

```sh
node <<'NODE'
const fs = require('node:fs')
const path = require('node:path')
const dir = path.join(require('node:os').homedir(), '.murir-tin')
fs.mkdirSync(dir, { recursive: true, mode: 0o700 })
const keys = ['JWT_ACCESS_SECRET', 'DATA_KEY', 'LOOKUP_KEY']
const lines = ['DB_PATH=' + JSON.stringify(path.join(dir, 'service.sqlite'))]
for (const name of keys) lines.push(name + '=' + require('node:crypto').randomBytes(32).toString('hex'))
fs.writeFileSync(path.join(dir, 'server.env'), lines.join('\n') + '\n', { flag: 'wx', mode: 0o600 })
NODE
node --env-file="$HOME/.murir-tin/server.env" server.js
```

Check `curl -fsS http://127.0.0.1:3000/readyz` from another terminal. The server listens on loopback. A fresh database includes sample locations and no accounts or trips. Without a relay, readiness reports `otp: false` and code requests return 503. See [operations](docs/operations.md) for the relay contract, TLS proxy and trip setup.

## Project guide

- [Security and privacy](SECURITY.md) covers trust boundaries, storage, retention and reporting.
- [Operations](docs/operations.md) describes setup, migrations, backups and release checks.
- [Contributor workflow](CONTRIBUTING.md) lists tests and manual checks.
- [Change history](CHANGELOG.md) records compatibility changes and outstanding work.
- [Automation rules](AGENTS.md) apply to future coding agents working in this repository.
