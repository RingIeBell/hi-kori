# Phase 39 — Learning session and resume

## Delivered

- Added injectable start, resume, and apply-action use cases. Start always includes the bundled `core` pack and includes other packs only when their installed version matches the catalog; card order follows the editorial catalog.
- Added injected session ID and clock ports so use cases remain deterministic under tests.
- Resume restores the newest active session. If the current card's saved response is `NOT_SURE`, it resumes directly in the Word Guide; completed sessions are not offered as resumable.
- Known/Not Sure responses and session progress now save in one Room transaction. This avoids a response being recorded without its matching index update if the process is interrupted. Stale duplicate events return the persisted state rather than advancing twice.
- Room can fetch the latest active session with stable timestamp tie-breaking.

## Tests and review

- Fake-store unit tests cover ordered full-deck start, Not Sure guide restoration after app restart, Known without opening the guide, repeated stale swipe protection, and an 80-card completion with exactly 80 unique responses.
- `:app:testDebugUnitTest` passed.
- `:app:assembleDebugAndroidTest` passed.
- `:app:connectedDebugAndroidTest` ran on the Pixel 8 API 36 emulator: all 11 instrumentation tests passed, including the atomic transition and active-session Room checks.
- Manual code review found no remaining issue in the Phase 39 changes.
