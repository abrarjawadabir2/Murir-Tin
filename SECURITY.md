# Security and privacy

## Reporting

Use GitHub private vulnerability reporting from the Security tab if it is available. Otherwise request a private channel from the repository owner without posting technical details publicly. Include the affected revision, expected behavior and a minimal example using synthetic data. Exclude credentials, identification documents, payment details, addresses and live location traces.

## Control boundaries

| Boundary | Controls | Remaining responsibility |
| --- | --- | --- |
| Android device | Android Keystore protects refresh credentials and address payloads. Access credentials are in memory. Cleartext API traffic and application backups are disabled. | Protect the device. A user-selected export is plain JSON and may be stored by the chosen document provider. |
| API | Verified sessions, database roles and resource ownership, request limits, origin checks and parameterized SQL | Restrict server access, terminate TLS and enforce quotas at the edge. Use a separate operator access log. |
| Storage | Salted Argon2id password hashes, keyed indexes and AES-256-GCM protection of profile, address, booking-detail and document payloads | Encrypt volumes and backups. Record IDs, relationships, fares, status, timestamps and review reasons can be readable. Keep sensitive details out of review reasons. |
| Live buses | Driver role and an active bus assignment are required to publish. Stale positions expire from the public feed after 60 seconds. | Publish only fleet telemetry authorized for public viewing. No driver identity or passenger tracking is needed in the feed. |
| Tickets | Server prices and a unique seat assignment per trip. A callback alone cannot confirm payment. | Require provider-side settlement, amount and currency checks, replay protection and reconciliation before enabling tickets. |

## Retention and account controls

- Android reads cached addresses for up to 24 hours for the signed-in owner. Logout attempts to clear that owner's cache. Quarantined legacy records remain separate. Offline logout cannot guarantee immediate server revocation.
- Expired sessions, challenges, proofs and limit buckets are swept every minute. Audit actors are pseudonymous. Audit events older than 30 days are removed by the same task. Protect these records as sensitive operational data.
- Passenger export and deletion require a valid session and current password. The export contains the account profile, saved addresses, recent location selections and booking details. It excludes credentials and other users' records.
- Deletion also requires explicit confirmation. It removes the passenger's live account, sessions, addresses, selections, outstanding holds and booking history unless financial or operator records require review. Backups, historical audit entries, legacy caches and previously exported files have separate lifetimes.
- Before handling real data, define retention for backups, operational documents, unclaimed legacy records and booking history. Reapply deletions during restores. Keep analytics and diagnostics free of personal records and precise coordinates.

## Incident response

Disable the affected integration, restrict access and preserve minimal redacted evidence. Revoke affected sessions and provider credentials. Rotate any secrets that previously appeared in code or history, even if removed from the current tree. The source scan checks a snapshot only.

A new JWT signing key invalidates old access tokens. Revoke refresh sessions separately. Changing `DATA_KEY` or `LOOKUP_KEY` without a tested migration prevents existing data from opening. Retain protected recovery material, test re-encryption and reindexing on an isolated copy, then follow the [recovery procedure](docs/operations.md).
