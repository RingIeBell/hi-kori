# Phase 35 — Japanese editorial review

## Review scope

Reviewed Japanese labels and usage contexts for all 80 cards, paired them against the English card IDs and Hangul targets, and checked the shared Japanese terminology guide.

| Deck cards | Source batch | Reviewed |
|---|---|---:|
| 1–20 | Phase 28 | 20/20 |
| 21–40 | Phase 29 | 20/20 |
| 41–60 | Phase 30 | 20/20 |
| 61–80 | Phase 31 | 20/20 |

## Editorial changes

- Replaced the obscure 「旧把撥駅」 with the recognizable phonetic 「クパバル駅」.
- Clarified Incheon’s 石南 station as 「石南（ソクナム）駅」 so Japanese readers do not confuse its name with Seongnam.
- Corrected Aeogae Station’s Line 5 neighbors to Gongdeok and Chungjeongno.
- Reworked the Korean-style hot dog and fried-chicken explanations to describe how people eat them naturally in Korea.
- Smoothed the market-sign description and kept Japanese public-wayfinding language consistent.

## Review result

All 80/80 records are approved. Japanese labels and contexts are present, concise, unique, and aligned with their English IDs and exact Hangul targets. The terminology guide explains how the app uses place names and Korean food terms.

## Verification

- `scripts/verify-phase35.ps1` validates all 80 English/Japanese card pairs, duplicate contexts, size limits, glossary completeness, and the editorial corrections above.
- Confirmed the expected missing-review-record failure before adding this report; all review checks now pass.
- Ran the full verifier suite for Phases 1–35 and `git diff --check`; all passed.

