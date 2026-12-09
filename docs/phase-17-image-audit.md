# Phase 17 — Existing image audit

Images were checked from the bundled files at full resolution and in a 4:3 contact sheet. File presence and the current focus point were also checked against `manifest.v1.json`. This is an asset-file audit; Compose card-crop verification belongs to Phase 41 because the card UI has not been implemented yet.

| Card | Target | Result | Finding |
| --- | --- | --- | --- |
| vocab-01 | 호떡 | Adjusted | The word is on the yellow counter sign near the lower edge. Focus point moved to that sign so a future focal crop can retain it. |
| life-1 | 화장실 | Pass | Korean restroom sign is visible on the station signboard. |
| vocab-03 | 명동역 | Replaced in Phase 36 | The new Commons entrance photo visibly reads `명동역 지하 쇼핑 센터`; the canopy is the focal point. |
| vocab-04 | 홍대입구역 | Pass | Station name is readable on the entrance pillars and station sign. |
| vocab-05 | 시장 | Pass | `광장시장` is prominent on the market exterior. |
| vocab-06 | 광화문역 | Replace | The sign shows `광화문` with line/exit context, but not a clearly readable full `광화문역`. |
| vocab-07 | 성수역 | Replace | The vertical station sign is cut at the image edge and does not show the full target cleanly. |
| vocab-08 | 여의도역 | Pass | Full station name is visible above the entrance. |
| vocab-09 | 핫도그 | Replace | Stall photo shows hot-bar menu text; the target `핫도그` is not visibly present. |
| vocab-10 | 출구 | Replace | The wayfinding board reads `나가는 곳` / “Way Out”; it does not teach the target word `출구`. |
| shop-2 | 환전 | Pass | `환전` is visible on the exchange-machine sign. |
| vocab-12 | 약국 | Pass | `약국` is readable on the pharmacy frontage. |
| vocab-13 | 택시 | Pass | `택시 타는 곳` is readable on the taxi-stand sign. |
| vocab-14 | 카페 | Pass | `카페` is prominent on the storefront sign. |
| vocab-15 | 삼겹살 | Pass | `삼겹살 전문` is prominent and correctly spelled. |
| vocab-16 | 치킨 | Pass | `치킨` is legible on the shop sign. |
| vocab-17 | 한복 | Pass | `한복` is legible on the store sign. |

## Follow-up

Four cards still need replacement before release: 광화문역, 성수역, 핫도그, 출구. Their replacement must show the exact target word at readable size, without relying on nearby English text or inference. Phase 41 must verify the actual Compose crop at device aspect ratios. The 명동역 replacement and image attribution are recorded in the Phase 36 QA report.

Source and license status are separate from legibility. The manifest currently marks 10 of these 17 images `REVIEW_REQUIRED`; those need rights review before release even when the word is readable.
