# Phase 37 — Image QA, cards 41–80

## Scope and method

Reviewed all 40 image records in the remaining Phase 20–23 batches using a contact sheet generated from the bundled 1280px assets. The target station names are visible on their source signs. All records identify a creator, a Commons source URL, and CC BY-SA 4.0 metadata. The images have not yet been checked in the actual Compose card crop; that is scheduled for Phase 41 after the card UI exists.

## Review notes

- Phase 20 cards 41–50: each platform sign shows the intended Korean station name. Card 43 (Yongdap) and card 49 (Nokbeon) have neighboring station names typical of platform wayfinding; the target remains visible.
- Phase 21 cards 51–61: the target is readable on station name boards or platform signs. Card 51 (`서울`) uses a larger Korail route board that also names nearby stations; verify target prominence in the actual card crop in Phase 41.
- Phase 22 cards 62–72: the target is readable on station signs. Card 63 is a large multi-line station board; the station name is prominent. Card 67 includes an adjacent restroom pictogram/sign; keep the station target as the crop focus.
- Phase 23 cards 73–80: the target is readable on station name boards or platform signs. Card 78 has a neighboring station name on the same sign; the target remains the primary label.

## Rights review

All 40 records are marked `VERIFIED`, with the author and Commons source URL recorded, and use CC BY-SA 4.0. The asset metadata has no embedded image edits beyond resizing to a Commons thumbnail. Attribution should remain available in the app's about/source credits before release.

## Verification

`scripts/verify-phase37.ps1` checks the 40-record set, image presence, exact ordered targets, focal-point ranges, and the author/source/license metadata. It validates catalog integrity; Phase 41 will validate rendered card crops.
