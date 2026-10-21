# Phase 41 — Learning card question screen

## Delivered

- Replaced the Learning placeholder with the current catalog photo and Korean target word, session progress, back navigation, and two blank cards behind the current card while another item remains.
- Kept meanings and pronunciation off the question screen. Added loading and recoverable back-navigation states.
- Added an asset image component that decodes catalog images on the IO dispatcher, downsamples large bitmaps, applies the catalog focal point during center crop, and provides an accessible fallback when an asset cannot load.
- Routed the persisted session ID into the screen and loads the session's current catalog card and next-card identity through an injected use case.
- Reviewed crops for all 80 catalog cards in a 1.2:1 card image frame. The Hongdae station entrance photo originally cropped out its station-name pillar; adjusted its focal point to retain the `홍대입구역` sign in the frame.

## Tests and review

- Added a use-case test for resolving the current and next card, and an Android Compose test for progress, current Korean word and image, blank rear cards, and hidden meaning.
- `:app:testDebugUnitTest` passed.
- `:app:connectedDebugAndroidTest` passed on Pixel 8: 14 tests, 0 failures.
- `:app:assembleDebug` passed.
- Code review found and fixed two implementation issues before commit: the focal crop used the wrong Compose alignment reference, and the screen test used an unavailable assertion API.

## Scope note

Swipe gestures, answer actions, favorites, and the dictionary guide remain in later phases. This phase only presents the question card and its stack.
