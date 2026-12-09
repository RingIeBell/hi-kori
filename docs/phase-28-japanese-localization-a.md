# Phase 28 — Japanese localization batch A

## Scope

Write Japanese labels and learner-facing contexts for deck cards 1–20, matching Phase 24’s English card IDs and Korean targets.

## Content decisions

- Use Japanese wayfinding terms such as 「出口」「両替」「薬局」 and established Japanese place names where familiar.
- Describe Korean foods by their local eating context, including what is distinctive about Korean-style hot dogs and samgyeopsal.
- Explain how each sign helps a Japanese-speaking visitor find a place or service, rather than mirroring English sentence structure.

## Verification and review

- `scripts/verify-phase28.ps1` checks ordered IDs against the English batch, Hangul target parity, required fields, size limits, and distinct contexts.
- Confirmed the validator fails before the Japanese batch exists, then passes for all 20 records.
- Reviewed all entries for natural Japanese phrasing and traveler context; no target mismatch or repeated explanation found.
