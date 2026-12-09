# Phase 27 — English localization batch D and glossary

## Scope

Complete English cards 61–80 and create the shared English terminology guidance for the full 80-card deck. Targets follow Phase 21 image 11, all Phase 22 images, and all Phase 23 images.

## Content decisions

- Keep station labels consistent while using well-known English names such as “Dongdaemun History & Culture Park Station.”
- Explain each sign’s practical destination or transit use in concise, visitor-friendly English.
- Preserve Korean food names when useful and explain them in familiar terms in the glossary.

## Verification and review

- `scripts/verify-phase27.ps1` validates the final 20 Hangul targets against image metadata, ordered IDs, concise/distinct contexts, glossary completeness, and 80 unique English card records across Phases 24–27.
- Confirmed a failing check when Phase 27 data was absent, then passed after completing the batch and glossary.
- Reviewed the 20 descriptions and glossary for naming consistency and practical context; no missing fields, repeated contexts, or mismatched image targets found.
