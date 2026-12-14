# TASK-006 — Refresh a session and detect reuse

Origin: spec.md §4 | Epic: EP-02 | Status: Ready
Dependencies: TASK-005


## Context and objective

An active user keeps working without logging in again. Each successful refresh rotates the refresh token. A reused old refresh token is treated as compromise of that token family.

## Functional requirements

- FR-1. A valid refresh issues a new 15-minute access token and a new refresh token, and invalidates the previous refresh token.
- FR-2. Presenting a refresh token that was already rotated or otherwise invalidated revokes the affected session token family.
- FR-3. Refresh updates last activity. Refresh is rejected when the session has been inactive for 7 days or has passed its 30-day absolute lifetime, whichever occurred first.
- FR-4. Other sessions of the same user are not revoked by a normal refresh or by reuse inside one family.

## Non-functional requirements

- NFR-1. Raw refresh tokens are never stored and never logged.
- NFR-2. Web cookie refresh uses the CSRF defense required by the approved transport: web refresh cookie, mobile refresh header.

## Business rules

- BR-1. "Token family" means the rotation lineage of one session, not every session of the user.
- BR-2. Automatic refresh while the user is active is allowed only inside the inactivity and absolute-lifetime rules above.

## Acceptance criteria

- AC-1. Given a valid refresh token inside both lifetimes, when the client refreshes, then the new access token expires in 15 minutes, the previous refresh token no longer works, and last activity is updated.
- AC-2. Given a refresh token that was already consumed, when the client presents it again, then the request fails authentication and every token in that session's rotation family is revoked.
- AC-3. Given a session whose last activity is 7 days ago or whose absolute lifetime has elapsed, when the client refreshes, then the refresh is rejected and no new access token is issued.
- AC-4. Given a second independent session, when the first session refreshes or trips reuse detection, then the second session remains active.
- AC-5. Given any refresh request, when logs are inspected, then they contain no raw refresh token and no access token.

## Edge cases and exceptions

- A revoked session cannot be refreshed.
- Clock source for the 7-day and 30-day rules is the server's UTC instants stored on the session (`created` / absolute expiry and last activity), not the client clock.

## Out of scope

- Password-change revocation (TASK-008).
- Explicit logout (TASK-007).

## Open questions

- OQ-035 transport and CSRF. The rotation and expiry rules themselves are approved.
