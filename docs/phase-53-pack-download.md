# Phase 53 — HTTPS pack download

## Delivered

- Added an injectable pack distribution port and HTTPS catalog/archive adapters. The catalog URL is configurable with the Gradle property `PACK_CATALOG_URL` and defaults to the project raw-content endpoint.
- Added archive size and SHA-256 verification, cancellation-aware streaming, download progress, ZIP entry/path/expanded-size limits, manifest validation, staged installation, rollback on failed replacement, and protected removal of the bundled core pack.
- Connected download, cancel, retry, progress, install, and removal actions to the offline content screen. Downloaded cards are merged into the word catalog, and their images/audio resolve from app-private files for offline use.
- Updated English and Japanese privacy copy to explain that optional packs are fetched over HTTPS only when requested.

## Tests and review

- `:app:testDebugUnitTest`, `:app:assembleDebug`, and `:app:compileDebugAndroidTestKotlin` passed.
- Added cases for required HTTPS/integrity metadata, safe archive size, duplicate cards, bilingual titles, and merging installed pack cards into the catalog. Existing test coverage also checks catalog media validation and offline screen states.
- Manual code review found and fixed a path traversal risk in pack removal, Android API 23 compatibility issues in bounded file/path handling, and rollback cleanup that could discard a previous installed version after a failed replacement.
- Emulator UI execution remains unavailable because the Pixel 8 AVD is offline.

## Deployment note

The app-side downloader is implemented, but the default remote index and optional pack archives have not been published or verified as reachable. A release requires an HTTPS `index.json` and ZIP archives matching the adapter schema; use `-PPACK_CATALOG_URL=https://.../index.json` to configure the catalog endpoint.
