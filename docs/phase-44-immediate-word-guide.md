# Phase 44 — Immediate word guide after “Not sure”

## Delivered

- A left swipe or the `Not sure` button now transitions directly to the same card's dictionary-style guide.
- The guide displays the photographed sign, Korean word, romanized pronunciation, culturally localized meaning and context for the device's English or Japanese locale, a visible favorite star, and a next-word action.
- Favorite state is read and changed through injected `ListFavorites`, `AddFavorite`, and `RemoveFavorite` use cases. The yellow star and its accessible label update in place.
- Added Japanese and English UI labels. Existing navigation coverage now matches the favorites shortcut independently of persisted favorite count.

## Tests and review

- Compose coverage verifies the guide displays the same card, pronunciation, meaning, context, image and accessible favorite action.
- Pixel 8 app-flow test starts a session, marks the first card Not sure, verifies its meaning immediately, adds it to favorites, then advances to the second card.
- The first full UI run exposed a pre-existing test assumption that the database always had zero favorites. The test now tolerates persisted state; rerun passed.
- `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest` (19 tests), and `:app:assembleDebug` passed.
