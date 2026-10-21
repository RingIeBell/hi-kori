# Phase 45 — Guide dismissal and card continuity

## Delivered

- Added a guide Close action and intercepted Android system Back while the guide is open; both return to the same unanswered question card. The guide also has an explicit home action.
- The Next word action advances from the guide and shows the next card or completion summary. The response remains saved at the initial Not sure action.
- `ApplyLearningAction`'s stale-state guard prevents a repeated Next action from the same guide snapshot from skipping another card.

## Tests and review

- Domain use-case test applies Next twice to the same guide state and verifies the session advances exactly once with one response.
- Pixel 8 app test opens the guide, closes it with the button, then opens it again and sends system Back; each returns to the original card.
- `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest` (20 tests), and `:app:assembleDebug` passed.
