# TASK-005 — Start a session

Origin: spec.md §4; data-model.md §1 | Epic: EP-02 | Status: Ready
Dependencies: TASK-004


## Context and objective

An existing user can start an independent session and receive a short-lived access token. A new login does not disconnect sessions already open on other devices.

## Functional requirements

- FR-1. Login with email and password creates one new session and a 15-minute access token.
- FR-2. The refresh token is opaque and cryptographically random. Only its hash is stored.
- FR-3. Existing sessions for that user remain usable after the new login.
- FR-4. Failed logins are rate limited according to OQ-008.
- FR-5. Web and mobile receive the refresh token according to OQ-035.

## Non-functional requirements

- NFR-1. Access tokens are validated for signature, algorithm, issuer, audience, and expiry on protected operations.
- NFR-2. Deployed environments use HTTPS/TLS. This task does not by itself provision certificates.
- NFR-3. Tokens never appear in logs, URLs, analytics, or error messages.

## Business rules

- BR-1. A session expires after 7 days without activity or 30 days from creation, whichever comes first. Enforcement of those limits during refresh is TASK-006. Login must set the session so those limits can be evaluated: creation time, last activity, and absolute expiry.
- BR-2. Wrong email and wrong password use the same safe authentication failure. Do not tell the client which of the two was wrong.

## Acceptance criteria

- AC-1. Given valid credentials and no rate limit, when the user logs in, then a new session exists, the access token expires in 15 minutes, and the stored refresh value is not the raw token.
- AC-2. Given another active session for the same user, when the user logs in again, then the earlier session is still active.
- AC-3. Given invalid credentials, when the user logs in, then no session is created and the failure does not say whether the email exists.
- AC-4. Given 5 failed attempts for that email within 15 minutes, when failed attempts exceed it, then further attempts are rejected until the approved window allows them.
- AC-5. Given a login response or its logs, when they are inspected, then they do not contain the password. The raw refresh token appears only in the channel the approved transport: web refresh cookie, mobile refresh header allows.

## Edge cases and exceptions

- A user with no account follows AC-3.
- Absolute expiry and inactivity are judged on refresh (TASK-006), not by deleting other devices at login.

## Out of scope

- Refresh rotation and reuse detection (TASK-006).
- Logout and password change (TASK-007, TASK-008).
- Google login.

## Open questions

- OQ-002 email normalization, shared with registration.
- OQ-008 failed-login threshold.
- OQ-035 how Web and Mobile transport the refresh token.
