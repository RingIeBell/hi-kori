# Phase 62 — Release candidate audit

## Scope

- Compared Android destinations and interactions with the supplied HTML prototype and the requirements recorded in the implementation plan.
- Audited manifest permissions, packaged assets, release lint, APK/AAB outputs, and the release build on an Android emulator.
- Recorded issues found during real navigation and fixed them before accepting the candidate.

## Screen and behavior matrix

| HTML flow | Android implementation | Result |
| --- | --- | --- |
| Home, settings, and offline content | Home destination with language, settings, favorites, and offline pack entry points | Pass |
| Full learning deck, answer by swipe or controls, progress and stacked-card presentation | Learning destination over the complete 80-card core deck; meaning is hidden before answer | Pass |
| Not sure opens word guide with meaning, pronunciation audio, favorite, and next word | Immediate guide sheet with these actions | Pass |
| Round completion and return home | Completion counts and return action | Pass |
| Favorites list and word details | Saved word list and detail view with image, Korean word, pronunciation, localized meaning, and audio | Pass |
| Settings, downloads, issue report, onboarding and language choice | Dedicated Android destinations/dialogs | Pass |

Category selection and HTML-only short-round choices are excluded in line with the requested full-deck/category-free learning flow. Optional downloadable packs are available alongside the bundled core deck.

## Audit and fixes

- Release lint initially found API 24 configuration and content-length calls on the API 23 minimum, plus a Compose configuration read warning. Added a version-safe locale helper, guarded content length access, and used `LocalConfiguration` for locale state.
- Disabled AAB language splits so locally selected English and Japanese resources are retained.
- Added the launcher icon required for a complete application package.
- Release UAT exposed an image path mismatch in learning, guide, favorites, and detail screens. Corrected paths and strengthened UI assertions to require an actual rendered image.
- Image decoding now runs on `Dispatchers.IO`; Compose image conversion remains on the composition thread to avoid snapshot observer concurrency errors.
- Returning home after a favorite save showed a stale count. Removed the first-resume suppression and added an end-to-end assertion for the refreshed favorite count.

## Validation

- `lintRelease`, `assembleRelease`, and `bundleRelease`: passed after fixes; no lint errors.
- `AppNavigationTest`: 6 passed, 0 failed; unit tests and Android test compilation passed.
- Release APK installed and exercised on the Pixel 8 API 36 emulator: onboarding, home, first question, not-sure guide, sign image, pronunciation action, favorite save, next question, refreshed home count, favorites list, and detail navigation all worked.
- Word detail visually checked: image and lesson content render. The current hotteok photo is clearly a street stall but shows multiple food/sign texts and its source is marked unverified; it is not acceptable for release image criteria.
- Manifest permission audit: only `INTERNET` (optional pack catalog/downloads) and `VIBRATE`; no storage, photo, or location runtime permission.
- Outputs: `app/build/outputs/apk/release/app-release-unsigned.apk` and `app/build/outputs/bundle/release/app-release.aab`. The APK is unsigned. A debug-key-signed copy was used only for emulator UAT, not for distribution.
- SHA-256 unsigned APK: `3D4C3DC6DCC85A48119C4E7FF1C0E25239E63D73F871CF0A84B50D8ADF6F1613`.
- SHA-256 AAB: `C84AA2E6BE67B8A872D9937BE40763A3AF0230A5CEA88BD05B6AD83E49F48772`.

## Release gate and review

Ten image records remain `REVIEW_REQUIRED`: hotteok, Hongdae Entrance Station, market, hot dog, exchange, taxi, cafe, samgyeopsal, chicken, and hanbok. Their source rights and target-word legibility need resolution in Phase 63 before release clearance. Other localization and device checks had no documented rejection requiring changes at this point.

Diff review found no remaining code issue in this phase. Phase 63 is required to resolve the asset gate; the final release regression belongs in Phase 66 after conditional fixes.
