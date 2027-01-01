# Murir Tin repository instructions

Apply these rules to Android, the API, tests and automation.

1. Read the relevant source and tests before editing. Preserve the application ID, existing user data and signing continuity. Keep changes focused and review the diff for unrelated edits.
2. Treat the mobile client, browser, QR input and Socket.IO messages as untrusted. Derive identity, roles, trip assignments, ownership, prices and booking status from server records. Check them on each protected operation.
3. Never add fallback credentials, OTP bypasses, client-controlled roles, plaintext private caches, cleartext production traffic or secrets in generated Android code. Never include real user records in fixtures or logs.
4. Keep guest browsing available. Label preview data clearly. Report missing providers accurately. Only a verified settlement may create a paid ticket. Never imply that emergency services received a request without confirmation.
5. Write migrations for existing databases, including a recovery plan and tests. Keep server keys separate from Android Keystore keys. Do not silently discard data on a failed migration.
6. Match the existing Kotlin/Compose and Node architecture. Measure a performance issue before introducing a second runtime. Keep new UI accessible and account for Bangla, English, large text, reduced motion and intermittent connectivity.
7. Run the applicable checks in CONTRIBUTING.md. Include changed behavior, test evidence, remaining warnings, deployment dependencies and rollback steps in the pull request. Distinguish local tests, emulator verification and real provider testing.
8. Use a review branch. Leave merging, production operations, real messaging, signing and release publication to an explicitly authorized release step.
