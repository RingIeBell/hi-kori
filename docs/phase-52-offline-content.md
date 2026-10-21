# Phase 52 — Offline content screen

## Delivered

- Added an Offline content destination from Home with localized loading, empty, load-error, bundled, installed, available, downloading, failed, and removal states.
- Added byte-size metadata to the catalog schema/parser and populated the core pack's size from the 80 card image/audio files (26,312,466 bytes, shown as 26.3 MB).
- Shows the always-bundled core pack as available offline and prevents its deletion. Installed optional packs can be removed; stale installed versions remain removable, and a failed removal can be retried.
- The catalog currently contains only the core pack. Optional-pack download controls remain disabled until Phase 53 connects the HTTPS delivery adapter.

## Tests and review

- `:app:testDebugUnitTest`, `:app:assembleDebug`, and `:app:compileDebugAndroidTestKotlin` passed. Tests cover byte metadata parsing/validation, bundled/installed/available mapping, size display, bundled protection, remove action, empty state, and download failure state.
- Emulator UI execution remains blocked because the Pixel 8 AVD is offline.
- Manual review checked byte aggregation, current/outdated installed states, bundled-pack protection, duplicate-removal input, retry after removal failure, and absence of any destructive action for the core pack. No remaining code defect was identified.
