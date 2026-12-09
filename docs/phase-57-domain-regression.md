# Phase 57 — Domain, locale, and content regression

## Delivered

- Extended locale resolution coverage for deterministic regional-language matching and last-resort fallback.
- Added full-catalog regression checks for 80 continuous editorial positions, exact core-pack ordering, and nonblank Korean, pronunciation, English, and Japanese content.
- Corrected catalog order values after the removed `포장` entry: cards after it were still numbered 18–80, leaving a gap and an 80th-position value for an 80-card deck. The remaining cards are now numbered 0–79 without changing IDs or their relative order.
- Existing regression suites cover deck combination and de-duplication, reducer transitions, use-case behavior across all 80 cards, parser/validator edge cases, and injected data ports.

## Tests and review

- `:app:testDebugUnitTest` passed: all 55 JVM tests.
- Confirmed `app/src/test/java` has no Android `Context`, instrumentation, HTTP, or URL-network client dependencies; these tests use local files and injected fakes.
- Reviewed the catalog diff: only `order` values after the removed slot changed; card IDs, content, media references, and pack membership remain intact.
