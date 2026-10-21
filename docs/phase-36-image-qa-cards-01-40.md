# Phase 36 — Image QA, cards 01–40

## Scope and method

Reviewed the first 40 bundled card photos from the image files and contact sheet at a 4:3 preview. This verifies the bundled source image and its visible target. It does not prove the final Compose crop; Phase 41 will check that against the implemented card UI and device frame.

## Findings

| Cards | Result | Notes |
| --- | --- | --- |
| 01–17 | Partial; follow-up required | Myeongdong was replaced with an image whose entrance canopy visibly reads `명동역 지하 쇼핑 센터`. The remaining previously recorded misses still need replacements: `광화문역` does not show the full target, `성수역` is cropped, `핫도그` is absent, and the exit photo says `나가는 곳` rather than `출구`. Ten other original image records still have unresolved rights metadata. |
| 18–28 | Visual pass at source level | Target station labels are present in their source photos. Jecheon is shown on the station frontage; check its actual card crop in Phase 41. |
| 29–39 | Visual pass at source level | Target station labels are present; several images contain neighboring station names as normal platform wayfinding. Check crop and target size in Phase 41. |
| 40 | Visual pass at source level | `청량리` is visible on the station sign. Check crop in Phase 41. |

## Myeongdong replacement

- File: `images/myeongdong-station-entrance.jpg`
- Target: `명동역`, visible on the entrance canopy; the photo also includes secondary Korean text.
- Source and license: LERK, Wikimedia Commons, CC BY-SA 4.0. The source URL and license are in `manifest.v1.json`.
- Focal point is set toward the canopy so the station name remains in the upper card crop.

## Outstanding release work

- Replace and re-review the four visually incorrect original cards: `광화문역`, `성수역`, `핫도그`, `출구`.
- Resolve rights for the ten remaining `REVIEW_REQUIRED` original photos before release.
- Verify all 40 photos in the actual Compose card crop in Phase 41.

## Verification

`scripts/verify-phase36.ps1` checks that the first 40 referenced files exist, the Myeongdong replacement is licensed and mapped to the correct card, and the known visual misses remain explicitly tracked. It is a content integrity check, not a UI test.
