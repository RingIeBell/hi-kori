# Phase 33 — Offline Korean pronunciation batch B and fallback

## Scope

Complete offline Korean speech records for cards 41–80 and define the no-local-Korean-voice behavior for the complete 80-card set.

## Fallback contract

- Prefer an installed, local `ko-KR` Android text-to-speech voice.
- Never fall back to a network speech service.
- If the device has no suitable offline Korean voice, return a localized unavailable message in English or Japanese without crashing the screen.

## Verification and review

- `scripts/verify-phase33.ps1` checks Phase 33 IDs, order, Korean text parity, offline configuration, bilingual fallback guidance, and exactly 80 unique speech records across both pronunciation manifests.
- Confirmed the expected missing-manifest failure before creating batch B; the completed manifest passes.
- Ran the verifier suite for Phases 1–33 and `git diff --check`; all passed.
