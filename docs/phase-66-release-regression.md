# Phase 66 — Final release regression

## Review finding and fix

Release UAT found the home hero still referenced the superseded `images/market-sign.png` after Phase 63 replaced that asset. Added a UI assertion that requires the home hero to decode as an image, reproduced the missing-image failure, and changed the path to `images/phase63-market.png`. The focused test passed after the fix.

## Regression results

- `:app:testDebugUnitTest`: passed (55 unit tests).
- `:app:compileDebugAndroidTestKotlin`: passed.
- `:app:connectedDebugAndroidTest`: 46 passed, 0 failed on Pixel 8 API 36; includes the home hero and ten replacement learning card image checks.
- `lintRelease`: passed with no lint errors.
- `assembleRelease` and `bundleRelease`: passed.
- `scripts/verify-phase38.ps1`: passed; 80 bilingual cards, all mapped images present, no unresolved rights reviews, current pack image size.
- English and Japanese editorial validators: passed.

## Installed release UAT

Installed the final release APK using a local debug-key-signed copy for emulator testing only. Cleared app data, completed onboarding, confirmed the home market photo rendered with the `시장` sign, opened the first learning card, and confirmed the `호떡` sign photo and word rendered clearly in the 1/80 card. The release APK itself remains unsigned for production distribution.

Screenshots: `app/build/outputs/phase66-home-fixed.png` and `app/build/outputs/phase66-question.png`.

## Final artifacts

- Unsigned APK: `app/build/outputs/apk/release/app-release-unsigned.apk` (55,518,262 bytes)
- AAB: `app/build/outputs/bundle/release/app-release.aab` (54,445,004 bytes)
- SHA-256 unsigned APK: `E1A02388C49B811451C894B9A58C2016170279E5F6852A3286697F6FA0A3CB81`
- SHA-256 AAB: `0C44A9F6D4289C7B2DE502089A148FD5AC8016F7D687C5364554CC32B49D04BB`

The final code review found and fixed the stale hero image path. No other blocking issue remains in the tested flows. Production signing credentials are not configured in this workspace; the emitted APK is unsigned, and the emulator test copy uses only the local debug key.
