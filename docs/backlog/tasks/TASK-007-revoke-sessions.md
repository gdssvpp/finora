# TASK-007 — Revoke sessions

Origin: spec.md §4 | Epic: EP-02 | Status: Ready
Dependencies: TASK-005


## Context and objective

The user can end the current session, end one listed session, or end all of their sessions. Ended sessions cannot be refreshed.

## Functional requirements

- FR-1. Logout revokes only the current session.
- FR-2. The user can revoke one of their own sessions without revoking the others.
- FR-3. The user can revoke all of their sessions, including the current one.
- FR-4. A revoked session's refresh token no longer produces an access token.

## Non-functional requirements

- NFR-1. A user cannot revoke another user's session.
- NFR-2. Cookie-based logout uses the CSRF defense from the approved transport: web refresh cookie, mobile refresh header.
- NFR-3. Security notifications for new access and for session end, if any, belong to TASK-034. This task must not pretend those notifications already exist.

## Business rules

- BR-1. Revocation is server-side. Deleting a token only on the device is not logout.
- BR-2. Password change revocation is TASK-008, not this task.

## Acceptance criteria

- AC-1. Given two active sessions, when the user logs out of the current one, then that session is revoked and the other still refreshes.
- AC-2. Given two active sessions, when the user revokes the other one, then only that other session is revoked.
- AC-3. Given several active sessions, when the user revokes all, then none of them can refresh.
- AC-4. Given a session that belongs to someone else, when the user tries to revoke it, then the operation is forbidden and the other user's session remains active.
- AC-5. Given logout, when logs are inspected, then they contain no token or cookie secret.

## Edge cases and exceptions

- Logging out an already revoked session does not fail in a way that restores it. It completes without creating a new session.

## Out of scope

- Refresh reuse handling (TASK-006).
- Account deletion (TASK-037).

## Open questions

- OQ-035, for how logout is authenticated on Web versus Mobile.
