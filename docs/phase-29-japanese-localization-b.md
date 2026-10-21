# Phase 29 — Japanese localization batch B

## Scope

Write Japanese names and practical usage explanations for station-sign cards 21–40, preserving the English batch’s order and Hangul targets.

## Content decisions

- Use Japanese kanji forms where place names are familiar and readable; use katakana for names where kanji would be obscure or misleading.
- Point travelers to useful destinations, transfers, or neighborhoods instead of translating each syllable.
- Keep station labels consistently marked with 「駅」.

## Verification and review

- `scripts/verify-phase29.ps1` checks all IDs and Hangul targets against the English source batch, Japanese station-label format, required fields, size limits, and unique contexts.
- Confirmed the expected missing-file failure before authoring; all 20 records pass after the content was added.
- Reviewed the Japanese names and local context against the source target list; no target mismatch or repeated explanation found.
