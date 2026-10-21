# Phase 42 — Swipe and answer input

## Delivered

- Added a left/right drag recognizer to the current card with a 120 dp horizontal threshold. Left resolves to `NOT_SURE`; right resolves to `KNOWN`.
- Vertical-dominant, short, and cancelled gestures return the card to its original position without recording an answer.
- Added direction cues while dragging and accessible `Not sure` / `I know it` answer buttons that use the same action path.
- The view model routes answers through the injected `ApplyLearningAction` use case. Known advances to the next question; Not sure records the response and shows a temporary saved-answer step until the dictionary guide phase.
- Added English and Japanese localized labels.

## Tests and review

- Unit tests cover both directions, exact/below-threshold drags, vertical-dominant drags, and cancellation.
- Pixel 8 Compose tests verify the vertical gesture is ignored, left and right gestures resolve correctly, and both accessible answer buttons dispatch the expected choice.
- `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest` (16 tests), and `:app:assembleDebug` passed.
- Code review removed per-pointer-event coroutine launches so the drag position updates sequentially and cannot race when the user moves the pointer quickly.

## Scope note

The full meaning/pronunciation guide for `NOT_SURE` is Phase 44; this phase displays a localized saved-answer step so the response can be persisted and the learner can continue.
