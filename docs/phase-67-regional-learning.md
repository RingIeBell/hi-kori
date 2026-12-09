# Phase 67 — Regional learning decks

## User decision and scope update

The user approved focused learning categories for Seoul, Busan, Jeju, Jeonju, and Daejeon, shown beneath the existing home hero and offline content controls. This supersedes the earlier Android design choice to keep learning category-free. The full sequential deck remains available.

Each regional deck is built from catalog metadata. Cards tagged for the chosen region are combined with shared everyday cards such as restroom, exit, pharmacy, café, and taxi signs. A card marked shared appears once in each regional deck, not once per tag. Cards outside the five supported region IDs remain available from the full deck until they can be placed accurately.

## Content added

- Expanded the bundled catalog from 80 to 96 cards with 16 regional entries: Busan transit/beach/food (6), Jeju Olle/food/citrus (4), Jeonju Hanok Village and food (3), and Daejeon transit/bakery (3).
- Tagged the existing Seoul station cards and 12 shared cards. The current resulting deck counts are Seoul 78, Busan 19, Jeju 16, Jeonju 15, and Daejeon 15.
- Added English and Japanese editorial records for the new cards. Regional claims are limited to destination/context associations; the catalog does not claim a shared Korean word is exclusive to a city.
- Added asset-level source and license records in `app/src/main/assets/catalog/phase67-images.json`. Wikimedia images are unmodified 1280-pixel thumbnails where available; source links and license identifiers are recorded. The Busan “수영 금지” image is a clearly described original learning illustration, not a photograph of an installed beach sign.

## Architecture and acceptance

- Region IDs live in the catalog data and a small domain enum. Home displays the supported region list and card counts using localized strings.
- Home passes the selected region to the existing session start use case. Deck filtering occurs in the domain use case, after installed-pack membership is resolved, preserving editorial order and the session's persistent card-ID snapshot.
- The schema and catalog validator reject unknown region IDs. Shared cards are filtered once into each regional deck.
- Tests cover region parsing, invalid region rejection, regional filtering with shared content, home category actions, and navigation into a regional session.
- Continue-learning copy describes the saved session as the current deck, since it may be a regional deck rather than the full catalog.
- No camera/OCR, location access, network dependency, account, or new permission is introduced.

## Verification

- `:app:testDebugUnitTest`: passed (60 tests).
- `:app:connectedDebugAndroidTest`: passed (53 tests on Pixel 8, API 36).
- `scripts/verify-phase38.ps1`: passed (catalog, translations, media rights, and pack size).

