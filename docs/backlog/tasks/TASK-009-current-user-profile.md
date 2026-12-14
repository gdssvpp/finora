# TASK-009 — Current-user profile

Origin: spec.md §3.4, §9; data-model.md §1 | Epic: EP-02 | Status: Ready
Dependencies: TASK-004


## Context and objective

The signed-in user can see and update their own profile. Editable fields are name, birth date, and email. There is no timezone field. Instants are displayed in `America/Sao_Paulo`.

## Functional requirements

- FR-1. The signed-in user can read their own profile.
- FR-2. They cannot read another user's profile through this operation.
- FR-3. Editable fields are only name, birth date, and email.

## Non-functional requirements

- NFR-1. The profile response never includes the password hash or any session token.
- NFR-2. Birth date is date-only and must not shift across timezones (TASK-003).

## Business rules

- BR-1. Email/password remains the identity. This task does not add a second login method.
- BR-2. Email stays unique after trim and casefold. Changing it does not revoke sessions. Birth date may be cleared. When a birth date is saved, it is not after the edit date in `America/Sao_Paulo` and it is at least 5 years before that date.

## Acceptance criteria

- AC-1. Given a signed-in user, when they request the current profile, then they receive their own identity data and not the password hash.
- AC-2. Given a request for another user's profile through this operation, when it is made, then it is rejected.
- AC-3. Given the approved profile rule, when the user updates an allowed field, then the new value is stored and a forbidden field is unchanged.
- AC-4. Given a birth date, when it is read in any timezone, then the calendar date is unchanged.

## Edge cases and exceptions

- An unauthenticated caller receives `UNAUTHENTICATED` (TASK-001).

## Out of scope

- Password change (TASK-008).
- Account deletion (TASK-037).
- Public user search.

## Open questions

None. Name, birth date, and email are editable. There is no timezone field. Do not add one.
