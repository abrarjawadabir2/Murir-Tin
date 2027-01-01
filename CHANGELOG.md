# Change history

## 1.1.0 · Unreleased

### Changes for passengers

- A guest can browse preview routes. Verified accounts unlock server-backed addresses and seat holds.
- Email and phone verification, password recovery and session renewal use the API. Sign-out controls distinguish this device from every device.
- Passengers can export their own account data through the Android file picker or confirm account deletion with their current password.
- Live positions come from assigned drivers. Empty and unavailable states replace invented live data. A seat hold is shown separately from a paid ticket.
- Emergency calling hands off to the system dialer. Local previews do not send alerts to responders.

### Engineering changes

- Added persistent SQLite storage, encryption for sensitive payloads, server-side authorization and transaction checks, and operator commands.
- Added a Room migration, Android Keystore protection, release shrinking, a verified Gradle wrapper, CI jobs, dependency update automation and a backend software bill of materials.
- Removed embedded service credentials and local login shortcuts from the active source. Rotate any previously issued credentials separately.

### Upgrade requirements

The new client and API must be rolled out together. Old on-device profiles cannot prove identity. Version 1 cache rows are quarantined during migration. The historical MySQL scripts are not imported. Follow [operations](docs/operations.md) before any rollout. This version has no production gateway or ticket issuer.
