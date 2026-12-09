# Phase 30 — Japanese localization batch C

## Scope

Write Japanese labels and visitor-oriented contexts for station-sign cards 41–60, with Hangul targets and ordering aligned to English Phase 26.

## Content decisions

- Use familiar Japanese kanji for place names where the form is recognizable and katakana where a phonetic reading is clearer.
- Describe transfers, parks, markets, and nearby districts in terms useful for planning a visit.
- Preserve route context without presenting every station as a Seoul destination; the batch includes nearby cities as well.

## Verification and review

- `scripts/verify-phase30.ps1` compares IDs and Hangul against the English source, enforces Japanese station labels, and checks content completeness, length, and context uniqueness.
- Confirmed the missing-file test fails as expected before adding content; all 20 Japanese records pass afterward.
- Reviewed station names and descriptions for clarity and unique visitor context; no target mismatch or duplicate explanation found.
