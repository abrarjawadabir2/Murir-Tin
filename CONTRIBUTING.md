# Verifying changes

Open a review branch and describe the behavior a passenger or operator will see. Include migration requirements and any provider dependencies. Keep user records, real credentials, signing files, service environments and generated binaries out of the diff.

## Local checks

Run from the repository root with JDK 21, Android SDK 36.1, Build Tools 36.0.0 and Node 24.12 or later in the 24 line.

```sh
git diff --check
bash scripts/scan-secrets.sh
(
  cd backend
  npm ci --ignore-scripts
  npm test
  npm audit --audit-level=high
)
./gradlew testDebugUnitTest compileDebugAndroidTestKotlin lintDebug assembleDebug
./gradlew connectedDebugAndroidTest
./gradlew --no-configuration-cache assembleRelease bundleRelease
```

The secret check scans the tracked HEAD snapshot. Install Gitleaks on macOS. Linux x86_64 can use the checksum-verified download in the script. Review staged and untracked files separately. Use an API 35 emulator for the device tests. Leave signing variables unset on development and CI machines.

## Before requesting review

- Check guest browsing with the API unconfigured. Confirm that login, holds and payments do not report success.
- On staging, verify email and phone, sign out, renew a session and reset a password. Repeat on a second device. Verify no old addresses appear after switching accounts.
- Use test records for the export picker. Cancel once, then verify the saved JSON contains only the selected account. Test wrong credentials, deletion cancellation and deletion of a disposable passenger. Confirm previous sessions stop working.
- Have two passengers request the same seat. Only one hold should succeed. Retry the same request and verify the booking ID stays stable. Check expired holds, end the trip and verify the live position disappears.
- Exercise large fonts, TalkBack, reduced motion, Bangla and English, rotation, denied camera access and loss of connectivity. Review the map's WebView settings if any origin or JavaScript behavior changes.
- Keep the lint report visible. Record any skipped steps, remaining warnings and needed operator work. Use [operations](docs/operations.md) for recovery and signing.

GitHub Actions runs API tests, dependency checks, Android builds and lint, emulator tests and a source scan. Reports, output checksums and the backend CycloneDX inventory are retained for seven days. A green run does not exercise production providers or sign a release.
