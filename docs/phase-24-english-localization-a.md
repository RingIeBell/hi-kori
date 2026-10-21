# Phase 24 — English localization batch A

## Scope

Author the English meaning label and real-world usage context for deck cards 1–20. The batch uses the existing 17 catalog card IDs in their current order, followed by three additional station-name cards from the first approved image batch: Wangsimni, Gyeongbokgung, and Gupabal. Localization records remain in a locale-specific source file so later batches can be edited and reviewed without mixing translation work into image attribution metadata.

## Content decisions

- Explain what a learner can identify or do with the sign in a Seoul travel setting.
- Use natural English sign vocabulary (for example, “Restroom,” “Exit,” and “Currency exchange”), not word-for-word Korean glosses.
- Explain Korean-specific food terms when a short familiar equivalent would be misleading.
- Keep labels to 80 characters and contexts to 220 characters; avoid repeated context strings.

## Verification and review

- `scripts/verify-phase24.ps1` validates locale/phase, exact card order and IDs, uniqueness, required text, whitespace, size limits, and distinct contexts.
- Verified the validator fails when the localization file is absent, then passes against the completed 20-card batch.
- Reviewed all 20 entries for the intended sign function and natural learner-facing English. No duplicated contexts or empty content found.
- Android unit tests, lint, and debug assembly were attempted. The Gradle process stopped at `hiltAggregateDepsDebug` without a final status; treat that run as inconclusive and retry before relying on it.
