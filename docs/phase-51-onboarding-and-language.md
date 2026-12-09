# Phase 51 — Onboarding and language selection

## Delivered

- Added a first-launch onboarding route with English and Japanese choices. The choice and completion flag are stored in DataStore; existing installs without the flag get onboarding once.
- Applied the saved language through a localized Android context so app strings, including navigation and settings, update without changing the device language.
- Added English/Japanese language controls to Settings so learners can switch later.
- Kept navigation's launch route stable while the first-run choice is saved, avoiding a start-destination graph replacement during navigation.

## Tests and review

- `:app:testDebugUnitTest`, `:app:assembleDebug`, and `:app:compileDebugAndroidTestKotlin` passed. DataStore tests verify Japanese, all settings, and the onboarding-complete flag survive store recreation; Compose source tests cover language choice and continuation.
- Emulator execution is still blocked by the offline Pixel 8 AVD.
- Manual review checked initial routing, duplicate Continue taps, language resource refresh, later Settings changes, and navigation stability. No remaining code defect was identified.
