# Phase 26 — English localization batch C

## Scope

Author English labels and everyday transit context for cards 41–60. These targets follow the approved media sequence: Phase 20 images 2–11 and Phase 21 images 1–10.

## Content decisions

- Labels consistently name the Korean sign as a station name.
- Contexts identify a useful line, transfer, nearby destination, or district; regional entries are described in their actual location.
- Use familiar English station names while preserving official distinctions such as Seoul Station, City Hall Station, and Jongno 5-ga Station.

## Verification and review

- `scripts/verify-phase26.ps1` checks exact IDs/order, target Hangul against image metadata, required and concise content, distinct contexts, and station labels.
- Confirmed the verifier failed before the localization file existed, then passed after the content was added.
- Reviewed names and transit context against image batch metadata; all 20 targets match and no contexts repeat.
