# Phase 32 — Offline Korean pronunciation batch A

## Scope

Prepare an offline Korean speech manifest for cards 1–40. Each ordered record reuses the exact Hangul learning target and stable card ID and declares `ko-KR` Android offline text-to-speech as its pronunciation source.

## Content decision

The workstation has no installed Korean speech voice, so these cards use the Android device’s locally installed Korean voice instead of generating synthetic audio with an English voice or adding 40 unusable files. The source phrase is bundled in the manifest; `networkRequired` is false. Phase 33 completes the remaining records and adds the missing-voice fallback contract.

## Verification and review

- `scripts/verify-phase32.ps1` checks 40 records, order and IDs against English cards 1–40, Hangul parity, Korean locale, offline provider, and network-free configuration.
- Confirmed the expected missing-manifest failure before creating the batch, then passed after generating it from the localization source.
- Ran all verifier scripts for Phases 1–32 and `git diff --check`; all passed.
