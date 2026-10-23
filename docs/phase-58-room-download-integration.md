# Phase 58 — Room and download integration

## Delivered

- Expanded Room tests to replace a pack version under the same pack ID and verify there is exactly one installed-pack row. Changed the DAO write from insert-only to Room `@Upsert`; otherwise a valid upgrade collided with the primary key.
- Added an emulator integration test that uses an in-memory Room database, temporary files/cache directories, and an injected archive source to verify archive installation, checksum validation, extracted media, Room index persistence, installed-content restoration, and joint file/database removal.
- Strengthened the v1→v3 migration test with existing session and installed-pack rows. It verifies row preservation and the `guideDismissed = false` migration default.
- Wired exported Room schema JSON files into `androidTest` assets so `MigrationTestHelper` can load and validate migration schemas.

## Tests and review

- `:app:testDebugUnitTest`, `:app:assembleDebug`, and `:app:compileDebugAndroidTestKotlin` passed.
- Emulator tests passed: `RoomRepositoryAdapterTest` (7 tests), `HttpPackDistributionIntegrationTest` (1 test), and `SignKoreanDatabaseMigrationTest` (1 test).
- A broader `connectedDebugAndroidTest` run encountered failures in existing `AppNavigationTest` cases with `Expected an activity context for creating a HiltViewModelFactory`; the run was stopped after two such failures, then the Phase 58 suites were run independently and passed.
- Review confirmed pack ID remains the database primary key, upgrades replace its version atomically at the row level, install files are restored through the manifest, and removal clears both the file tree and Room index.
