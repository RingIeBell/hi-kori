# Phase 61 — Offline, device, and performance checks

## Changes

- Added an offline navigation check for the bundled deck, local sign image, word guide, and meaning.
- Added a StrictMode instrumentation check for disk and network I/O on the UI thread while starting a round and saving an answer.
- Made the compact-screen test scroll the offline status, question word, answer action, and guide meaning into view so it checks reachable content across short viewports.

## Validation

- Pixel 8 API 36 AVD with all active networks disabled (`Active default network: none`): bundled 80-card deck, image, and guide loaded without network.
- Compact display at 360×640, 160 dpi, font scale 1.25: offline question and guide passed; answer and meaning remained reachable by scrolling.
- Compact landscape display at 640×360, 160 dpi, font scale 1.25: offline question and guide passed. The same flow was also exercised after switching between portrait and landscape display profiles; Phase 60 recreation validation retained 2/80 progress.
- StrictMode detected no UI-thread disk or network I/O during round creation and answer persistence.
- Restored emulator defaults: 1080×2400, 420 dpi, font scale 1.0, automatic rotation and networking enabled.
- Default-profile navigation regression: 6 passed, 0 failed. Unit tests and Android test compilation passed.
- Cold launch baseline on the AVD: 1.9 s; app PSS 112 MB; available `/data` storage 4.1 GB. The frame report covered only 11 cold-start frames and is too small to treat as steady-state performance data.

## Review

- Confirmed image and catalog asset reads use `Dispatchers.IO`; session creation, answer persistence, settings writes, and favorites use coroutine/Room or IO dispatchers.
- No crash, ANR, main-thread I/O violation, or offline startup dependency found in this phase.
