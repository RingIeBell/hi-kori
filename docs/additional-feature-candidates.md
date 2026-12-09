# Additional feature candidates

This is an idea backlog, not an approved implementation scope. Promote a candidate to the implementation plan only after product review, UX definition, and effort/success criteria are agreed.

## Product constraints to preserve

- The core job is helping visitors recognize real Korean signs in short sessions before and during a trip.
- Keep the primary learning flow usable offline and avoid accounts, synchronization, ads, and paid locks unless the product direction is explicitly revised.
- Keep the app light and approachable for first-time learners; avoid making travel logistics or generic phrase translation the main experience.
- Treat English and Japanese meaning/context as editorial content, not literal translations. Record media rights and review regional/cultural claims.
- Follow the Android design's light hexagonal boundaries, constructor injection at the composition root, and TDD for state and persistence changes.
- The full deck remains available, and the user has now approved focused regional decks. Each regional deck includes cards tagged for that region plus shared everyday signs.

## Candidate 1 — Explore signs by destination

**Status:** Selected by the user and implemented in Phase 67.

Let visitors explore sign collections associated with places they plan to visit. Initial destinations to consider: Seoul, Busan, Jeju, Gyeongju, Jeonju, Gangwon-do, Incheon, and Suwon. A destination page could group familiar sign examples by travel moment, such as arriving, getting around, eating, and visiting attractions. Downloaded collections should work offline.

Keep this distinct from a promise that a word is exclusive to a region. Most signs are shared nationwide; regional content should use verified local examples, foods, place names, and context, with clear editorial review. An optional trip list could let a learner save destinations without requiring an account or precise location access.

**Why it fits:** It connects sign recognition to places a visitor expects to see and makes the content feel relevant before boarding.

**Open questions:** Which destinations have enough reviewed examples to launch? Should destination collections be a browse-only entry point into the existing deck, or get a separate short session? How should destination-specific content be distinguished from nationwide signs?

## Further candidates

### Candidate 2 — First-hour arrival set

A compact, downloadable set of signs commonly encountered between arrival and the first city transfer: immigration, baggage, exits, transport, and ticketing. Each card explains what the sign helps the traveler do, while avoiding claims that signs guarantee a route or current service status.

### Candidate 3 — “Spot it in the wild” observation missions

Offer optional, offline prompts such as “find an exit sign” or “notice the word for entrance” and let learners mark a prompt complete manually. No camera, image upload, GPS, or account is needed. This encourages applying learned words during a trip while keeping privacy and implementation scope small.

### Candidate 4 — My confusing signs review

Let learners mark cards as “easy” or “confusing” and revisit the confusing set in a short review. Keep the choice local and private. This should complement the existing sequential deck without adding a large spaced-repetition system before validating the need.

### Candidate 5 — Sign-reading mini lessons

Short visual lessons for recurring sign patterns: common place labels, directional arrows, floor numbers, and common endings or abbreviations. Use real, rights-cleared examples and keep explanations concise. Measure whether learners understand more signs, not just whether they finish lessons.

### Candidate 6 — Context and etiquette notes

Add an optional one- or two-sentence note when a sign has a useful local convention or could be misunderstood. Examples should be specific, reviewed, and non-stereotyping; this is not a general culture-guide section.

### Candidate 7 — Sign camera and personal collection

Let a traveler take or choose a photo of a Korean sign. The app recognizes visible Korean text, explains the sign's likely meaning and use, and lets the learner save the sign to a personal collection. A saved item could keep the original photo, recognized text, explanation, and the place or note the learner adds. This turns the trip into a way to discover and collect real signs, while connecting each discovery back to the app's learning goal.

Treat recognition as a best effort: show the recognized text for correction, explain uncertainty when the image is blurry or ambiguous, and never present a guess as authoritative travel or safety guidance. Prefer on-device processing and local-only storage; if a later design requires a network service, explain exactly what image data leaves the device and ask before sending it. User photos must not be reused as app content without separate permission and rights review. Consider a system photo picker as a lower-friction first step, with camera capture as a separately reviewed addition.

**Why it fits:** It gives the learner a personal “sign collection” to build during a trip, similar to collecting finds, and provides a reason to reopen the app after each lesson.

**Scope conflict:** The current PRD/SRS and Android design explicitly exclude camera/OCR from the initial scope. Keep this as a post-MVP candidate until product scope, permission/privacy behavior, OCR and language support, offline expectations, error handling, and content-rights implications are reviewed. Adding it would require new acceptance criteria, an updated plan, and TDD coverage for recognition results, corrections, failure states, and collection persistence.

## Suggested discovery order

1. Validate the destination collections with a small reviewed sample for Seoul, Busan, and Jeju, then check whether the same model works for Gyeongju, Jeonju, Gangwon-do, Incheon, and Suwon.
2. Prototype the first-hour arrival set using existing cards where possible.
3. Test whether learners want a confusing-sign review before adding richer tracking or personalization.

Candidate 1 was selected by the user and added to the Phase 67 implementation plan. Candidates 2–7 remain ideas only and do not change the build scope unless separately selected.
