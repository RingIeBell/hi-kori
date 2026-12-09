# Phase 68 — regional sign-photo refresh and randomized practice

## Regional card standard

- Every regional card uses a photograph of a physical sign, station-name board, street sign, storefront sign, or on-site information board.
- Seoul already exceeds the five-photo minimum with station signage. Busan has seven dedicated sign photos; Jeju, Jeonju, and Daejeon each have five.
- Food, animal, fruit, landscape, and illustrative images were removed from the regional learning-card flow.
- New photo attribution and license data are recorded with each card in `catalog/manifest.v1.json`; assets are bundled for offline use.

## Practice order

- A new learning session snapshots a shuffled card list after the installed-pack and regional filters are applied.
- The shuffled list is persisted with the session, so an in-progress round remains stable across navigation and app restarts.
- `LearningDeckShuffler` is injected into `StartLearningSession`; production uses `RandomLearningDeckShuffler`, while unit tests use a deterministic shuffler.
