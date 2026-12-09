# Phase 48 — Favorites list

## Delivered

- Replaced the home Favorites placeholder with a localized saved-word list showing the sign photo, Korean text, romanization, and the learner's English/Japanese gloss.
- Preserved repository order, filtered duplicate card IDs and catalog-orphaned entries, and added a helpful empty state.
- Added per-row remove actions and navigation into the favorite detail route (the detail contents are Phase 49).
- Refreshes the home favorite count when the home destination resumes after returning from another screen.

## Tests and review

- `:app:testDebugUnitTest`, `:app:assembleDebug`, and `:app:compileDebugAndroidTestKotlin` passed. Tests cover order preservation, duplicate/missing IDs, empty state, and row open/remove callbacks.
- Emulator UI execution remains blocked because the Pixel 8 AVD reports `offline`; UI test sources compile.
- Manual review checked simultaneous removals against stale list snapshots, stable Room ordering, accessible remove labels, and home count refresh on return. No remaining code defect was identified.
