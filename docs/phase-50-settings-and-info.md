# Phase 50 — Settings and app information

## Delivered

- Replaced the settings placeholder with persistent controls for automatic pronunciation, answer sound effects, and Reduce Motion.
- Added save-in-progress and save-error feedback; updates are serialized so quick changes to separate options are not overwritten by stale snapshots.
- Added localized free-app and privacy information. The copy matches this build's merged manifest: learning state is local, no account is required, and the app currently requests no network permission.
- English and Japanese labels include descriptive switch semantics and 48dp platform switch targets.

## Tests and review

- `:app:testDebugUnitTest`, `:app:assembleDebug`, and `:app:compileDebugAndroidTestKotlin` passed. Existing DataStore tests verify all saved preferences survive store recreation; the settings UI test covers toggle callbacks and information labels.
- Emulator UI execution is still unavailable because the Pixel 8 AVD is offline.
- Manual review checked serialized preference writes, failure recovery, reloading settings on screen recreation, switch accessibility, and the privacy statement against the merged manifest. No remaining code defect was identified.
