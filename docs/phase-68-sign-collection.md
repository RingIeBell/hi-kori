# Phase 68 — Sign camera and personal collection

## Product decision

The user selected Candidate 7. This phase creates the collection tab and its local persistence boundary only. Camera capture, user-drawn cropping, and OCR are deliberately deferred to the next phase. The eventual feature stays local to the device: no account, upload, cloud OCR, or reuse of a visitor's photo.

## Flow

1. The learner opens **My collection** from the home screen.
2. An empty-state explains that camera collection will arrive next.
3. A later phase will add capture, crop selection, on-device OCR, correction, and local persistence.

## Acceptance criteria

- The learner can open My collection from home and return safely.
- The empty state clearly sets the expectation for the upcoming camera-and-crop workflow.
- The data boundary is local-only and ready for future collection entries.
