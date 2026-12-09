# Phase 43 — Known answer path and completion summary

## Delivered

- The right swipe and `I know it` action persist a `KNOWN` response through `ApplyLearningAction`, move forward without opening the word guide, and display the next question.
- Completing the final card displays a localized session summary with the total deck, known count, and not-sure count.
- Added `LoadLearningSummary` as an injected use case. It reads only completed sessions, restricts answers to the session's card IDs, and deduplicates responses by card.
- Kept meanings and pronunciations out of the question and completion screens.

## Tests and review

- Added a TDD test that first failed because summary data did not exist, then verified an 80-card session with 79 known answers and one not-sure answer; an active session produces no summary.
- Compose test verifies the completion screen displays the localized summary values.
- Existing Phase 39 use-case tests verify a known response advances exactly one card, does not open WordGuide, and stale duplicate actions do not record a second response.
- `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest`, and `:app:assembleDebug` passed.
