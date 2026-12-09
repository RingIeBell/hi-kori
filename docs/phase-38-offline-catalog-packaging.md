# Phase 38 — Offline catalog packaging

## Delivered

- Combined the 17 original learning cards and the 63 additional station-sign cards into `catalog/manifest.v1.json`.
- Added English and Japanese labels and learner-friendly context to every card, with Korean pronunciation romanization and verified image source metadata.
- Packaged all 80 cards into the existing `core` pack, preserving the original 17 card order at the start and then continuing through the station-sign cards. This is the single free starter pack; no categories or network downloads are required to read the content.
- Kept content and images in Android assets. The 80 image files referenced by the manifest occupy about 25 MB before APK compression.
- Kept rights review visible: ten original photos remain marked `REVIEW_REQUIRED`; the catalog parses and loads offline, but rights are not release-ready until those are resolved.

## Tests and checks

- `AssetWordCatalogTest` loads the manifest through its injected reader, checks 80 cards and the all-card core pack, validates every bundled media path, and records the ten unresolved rights items.
- `CatalogManifestJsonParserTest` retains the original 17-word ordering assertion and now checks the complete 80-card manifest, localizations, pack membership, and validator outcome.
- `scripts/verify-phase38.ps1` checks unique ordered cards, bilingual content, all local images, pack coverage, and local speech catalog alignment.
- The first test runs correctly exposed two stale 17-card assumptions; those were updated while retaining an assertion for the original 17-card order. `:app:testDebugUnitTest` now passes all 33 tests.

## Scope notes

The pronunciation catalog describes Android's Korean offline TTS provider and does not bundle synthesized audio. Devices without a Korean offline voice need the graceful fallback already specified in Phase 33; playback integration is planned for Phase 46.
