# Phase 25 — English localization batch B

## Scope

Author natural English labels and practical usage contexts for deck positions 21–40. Entries follow the approved image metadata order: eight remaining images from Phase 18, all eleven images from Phase 19, and the first image from Phase 20. Each English label identifies the pictured Hangul as a station name, including Jecheon’s railway station sign.

## Content decisions

- Explain how a visitor uses the station name or what destination it identifies.
- Use established English names for Seoul and regional stations, retaining forms such as “Jongno 3-ga” and “Hongik University Station.”
- Give useful local context without implying every station is in Seoul; the batch includes Jecheon and Yangsan.

## Verification and review

- `scripts/verify-phase25.ps1` checks exact deck IDs/order, all 20 Hangul targets against their image manifests, required/concise fields, distinct contexts, and station labels.
- Verified the validator fails before the localization file exists, then passes after authoring the batch.
- Ran the complete verifier suite for Phases 1–25 and `git diff --check`; all passed.
- Reviewed English names and usage contexts against the corresponding image metadata. No mismatched targets or duplicated contexts found.
