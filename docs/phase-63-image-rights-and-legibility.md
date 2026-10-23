# Phase 63 — Image rights and target legibility

## Replacements

Replaced all ten original photos whose reuse rights were not established. New photos are generated assets, are credited as AI-generated in word details, and their manifest source links to the OpenAI Terms of Use. The Terms state that, as between OpenAI and the user and to the extent permitted by law, the user owns the Output. See [OpenAI Terms of Use](https://openai.com/policies/terms-of-use/).

| Word | Bundled image | Review |
| --- | --- | --- |
| 호떡 | `phase63-hotteok.png` | Exact target on the stall sign; food stall context visible |
| 홍대입구역 | `phase63-hongdae-station.png` | Full station name on the entrance canopy; station entrance visible |
| 시장 | `phase63-market.png` | Exact target on the market entrance sign |
| 핫도그 | `phase63-hotdog.png` | Exact target on the street cart sign; food visible |
| 환전 | `phase63-exchange.png` | Exact target on the exchange kiosk header |
| 택시 | `phase63-taxi.png` | Exact target on the taxi stand sign; waiting taxi visible |
| 카페 | `phase63-cafe.png` | Exact target on the cafe awning; storefront visible |
| 삼겹살 | `phase63-samgyeopsal.png` | Exact target on the restaurant sign; full storefront visible |
| 치킨 | `phase63-chicken.png` | Exact target on the shop sign; full storefront visible |
| 한복 | `phase63-hanbok.png` | Exact target on the store sign; garments and entrance visible |

The text was checked at source resolution. Longer words use visible syllable spacing on the sign, with the target syllables spelled correctly. Focal points keep each main sign within the learning image's 1.2 aspect-ratio crop. Superseded, unreferenced photos were removed from the packaged image directory.

## Catalog and rights verification

- Updated all ten manifest references, alt text, focal points, and attribution records.
- No bundled card remains `REVIEW_REQUIRED`; the catalog validator now reports release-ready media.
- Updated the core pack's image byte count to 45,354,753 based on its 80 referenced image files.
- Unit tests check that every manifest asset exists and that no unresolved rights review remains.
- Added an Android UI test that visits cards 1–17 and asserts an actual decoded image on each of the ten replacement learning cards.

## Tests

- `:app:testDebugUnitTest`: passed after updating the release-readiness expectation and core pack image size.
- `:app:compileDebugAndroidTestKotlin`: passed.
- `:app:connectedDebugAndroidTest`: 46 passed, 0 failed on Pixel 8 API 36 emulator.

## Review

Reviewed the manifest diff and asset references. Replacement images use the existing `CatalogAssetImage` path and focal crop; no runtime architecture or dependency changes were needed. No unresolved image-rights items remain in the bundled deck.
