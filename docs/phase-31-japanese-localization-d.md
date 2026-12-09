# Phase 31 — Japanese localization batch D and glossary

## Scope

Complete Japanese cards 61–80 and the shared Japanese terminology guide. The batch preserves the English Phase 27 card order and Hangul targets.

## Content decisions

- Use established Japanese forms for transit destinations, with katakana for names where a kanji form would be unclear.
- Describe practical visitor destinations such as markets, campuses, parks, and performance districts.
- Keep explanations idiomatic to Japanese travel guidance and preserve Korean food terms with short cultural context in the glossary.

## Verification and review

- `scripts/verify-phase31.ps1` checks Phase 31 order, target Hangul against English, Japanese station-label format, context completeness/uniqueness, glossary terms, and all 80 English/Japanese card pairings.
- Confirmed the expected missing-file failure before adding the content; all 20 records and the paired 80-card set pass.
- Reviewed all entries and the glossary for naming consistency and visitor usefulness; no missing data or target mismatch found.
