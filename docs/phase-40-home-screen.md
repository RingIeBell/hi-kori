# Phase 40 — Home screen

## Delivered

- Replaced the starter title with an English/Japanese home screen showing a real Korean market sign, the full catalog count, offline availability, favorite count, settings access, and a full-deck start action.
- Added resume access when an active learning session exists. Starting or resuming saves/loads the session before routing; navigation uses single-top destinations to avoid duplicate screens on repeated taps.
- Added loading, retry, and failure states. The hero photo loads from the offline catalog assets on an IO dispatcher with a downsampled bitmap; a missing asset uses a labeled fallback surface.
- Added placeholder destinations for Learning, Favorites, and Settings so each home action has a safe route while its full screen is implemented in later phases.
- Fixed the Hilt manifest-path binding exposed when the new home view model began loading the catalog. The fixed asset path now stays inside `AssetWordCatalog` instead of appearing as an unresolved injected `String`.
- Reviewed the actual Pixel 8 screen and moved the title below the actions row after finding the Settings button compressed vertically on a narrow screen.

## Tests and review

- `HomeScreenTest` checks the full 80-card count and the start, resume, favorites, and settings callbacks.
- `AppNavigationTest` verifies the home actions open their routes and wait for asynchronous session creation before checking Learning navigation.
- `:app:testDebugUnitTest`, all 13 Pixel 8 instrumentation tests via `:app:connectedDebugAndroidTest`, and `:app:assembleDebug` passed after the final layout adjustment.
- The emulator showed a System UI non-response dialog during a manual capture; Android logs contained no app ANR. This is recorded as an emulator capture condition, not an app test failure.
