# TASK-008 — Change password

Origin: spec.md §4 | Epic: EP-02 | Status: Ready
Dependencies: TASK-005


## Context and objective

A signed-in user can replace their password. When they do, every active session ends, so a stolen refresh token cannot survive the change.

## Functional requirements

- FR-1. Password change requires the current password and a new password that meets 8–20 characters with at least one letter, one digit, and one special character.
- FR-2. On success, every active session of that user is revoked.
- FR-3. The new password is stored only as a hash. The old password hash is not kept as a usable secret.

## Non-functional requirements

- NFR-1. Neither password appears in logs, errors, or the response.
- NFR-2. Hashing follows the same approved strong-hash requirement as registration.

## Business rules

- BR-1. A wrong current password changes nothing and revokes nothing.
- BR-2. After success, the user must authenticate again. This task does not silently start a replacement session.

## Acceptance criteria

- AC-1. Given the correct current password and a new password allowed by OQ-001, when the user changes it, then the old password no longer logs in, the new password does, and every previously active session is revoked.
- AC-2. Given a wrong current password, when the user submits a change, then the password and the sessions stay as they were.
- AC-3. Given a new password rejected by OQ-001, when the user submits it, then nothing changes.
- AC-4. Given a change attempt, when logs and the response are inspected, then they contain neither password nor password hash.

## Edge cases and exceptions

- Changing to the same password is rejected as a policy failure if OQ-001 says so; otherwise it is still a successful change that revokes all sessions. Until OQ-001 is accepted, do not choose this. Recorded so the question stays visible: fold "same as current password" into the OQ-001 answer if you care. Suggested addition to OQ-001: reject a new password equal to the current one.

## Out of scope

- Email change.
- Forgot-password or email reset. Not in the V1 baseline.

## Open questions

- OQ-001 password policy, including whether the new password may equal the current one (see edge case above).
