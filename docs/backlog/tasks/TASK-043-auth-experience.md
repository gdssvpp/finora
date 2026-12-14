# TASK-043 — Authentication experience

Origin: spec.md §4, §13.3 | Epic: EP-12 | Status: Ready
Dependencies: TASK-005, TASK-007, TASK-008, TASK-009, TASK-042


## Context and objective

Web and Mobile let a person register, sign in, stay signed in while active, sign out, change password, and see their profile. Both use the same account rules. Token storage differs by platform as OQ-035 decides.

## Functional requirements

- FR-1. The user can complete the flows that TASK-004 through TASK-009 expose, in Brazilian Portuguese, with the visual system from TASK-042.
- FR-2. Web keeps the refresh token only in the approved cookie and keeps the access token in memory where practical.
- FR-3. Mobile stores refresh material only in platform secure storage, using the transport from the approved transport: web refresh cookie, mobile refresh header.
- FR-4. Session expiry returns the user to sign-in without showing a stale private screen as if it were authorized.
- FR-5. The user can log out of the current session, revoke another listed session, and revoke all sessions.

## Non-functional requirements

- NFR-1. The client does not treat a hidden route as authorization. The server remains the authority.
- NFR-2. Passwords and tokens are not written to logs, URLs, or analytics.
- NFR-3. Errors from TASK-001 are shown as safe messages. Field errors point at the field.
- NFR-4. Forms are labeled, keyboard accessible on Web, and not covered by the keyboard on mobile.

## Business rules

- BR-1. A new sign-in does not claim to have signed out other devices. The user can see that other sessions still exist and can revoke them (TASK-007).
- BR-2. Password change ends by requiring sign-in again (TASK-008).

## Acceptance criteria

- AC-1. Given valid registration and login rules from the Ready identity tasks, when the user completes them on Web and on a mobile viewport, then they reach the signed-in shell and no token appears in the URL.
- AC-2. Given Web, when the session is inspected, then the refresh token is not readable by script (HttpOnly cookie) and the access token is not in local persistent storage.
- AC-3. Given Mobile and the approved transport: web refresh cookie, mobile refresh header, when the refresh token is stored, then it is in platform secure storage and not in a URL.
- AC-4. Given an expired session, when the user continues, then they are asked to sign in again and private data from the old session is not shown as current.
- AC-5. Given two sessions, when the user revokes one and then all, then the screens follow TASK-007.
- AC-6. Given a password change, when it succeeds, then the user must sign in with the new password.

## Edge cases and exceptions

- Rate-limited login shows a safe failure, not a stack trace (OQ-008, TASK-005).
- The client does not offer Google sign-in.

## Out of scope

- Forgot-password email. Not in the baseline.
- Push notifications.

## Open questions

- OQ-035 mobile refresh transport. Web cookie rules are already approved and still listed here so the client does not invent a second web store.
