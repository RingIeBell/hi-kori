# Phase 55 — Session recovery

## Delivered

- Learning now restores the exact saved screen from the session ID after process recreation: the current question, an open “not sure” guide, or the completed summary.
- Persisted guide dismissal so a guide the learner closed does not unexpectedly reopen after returning to the app. Added a Room 2→3 migration; the earlier 1→2 issue-report migration remains chained.
- Starting a fresh round transactionally replaces any incomplete session. If session restoration fails, Home offers a safe fresh-start action alongside retry, allowing a malformed active row to be replaced.
- Session transitions and responses continue to save atomically. Offline learning recovery does not require a network request.

## Tests and review

- `:app:testDebugUnitTest`, `:app:assembleDebug`, and `:app:compileDebugAndroidTestKotlin` passed.
- Added regression coverage for restoring an open guide, restoring a dismissed guide as its question, resuming by a specific session ID, a fresh-session recovery action, Room persistence of guide dismissal, and replacement of an active session. Added a Room migration test from schema v1 through v3.
- Manual review confirmed that closing a guide persists before navigation, an answer/advance resets the dismissal flag for the next card, completed sessions restore their summary, and a fresh session clears malformed active rows through Room foreign-key cascades.
- Instrumentation could not be executed because the local ADB daemon is unavailable; all instrumentation sources compile.
