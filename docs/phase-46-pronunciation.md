# Phase 46 — Pronunciation playback

## Delivered

- Connected the word guide's pronunciation button to the injected pronunciation player. The guide remains open while audio plays and disables repeat taps until playback finishes or reports an error.
- Added Korean Android TextToSpeech fallback when a card has no bundled audio or an audio asset cannot be opened or played. Bundled audio remains preferred.
- Wired the saved `autoPlayPronunciation` preference to play the current guide word automatically. Settings UI is delivered in Phase 50.
- Playback requests use a generation token. A newer request or `stop()` cancels the current MediaPlayer/TTS request and suppresses stale completion callbacks; TTS initialization queues only the latest request.
- Added English and Japanese playback labels and tests for the guide action, missing audio fallback, unsafe-path fallback, rapid replacement, and stopping.

## Tests and review

- `:app:testDebugUnitTest` and `:app:assembleDebug` passed.
- `:app:connectedDebugAndroidTest` could not complete: the Pixel 8 emulator stopped responding to `adb shell` during the `notSure` navigation test, and the filtered retry timed out while querying device properties. The test changes compile successfully; emulator execution remains unverified.
- Manual code review checked stale callbacks, missing/invalid asset fallback, queued TTS initialization, rapid playback replacement, stopping on guide dismissal, and non-blocking UI error handling. No remaining code defect was identified.
