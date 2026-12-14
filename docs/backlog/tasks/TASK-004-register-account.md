# TASK-004 — Register an account

Origin: spec.md §4; data-model.md §1 | Epic: EP-02 | Status: Ready
Dependencies: TASK-001, TASK-003


## Context and objective

A person can create an account with email and password so they can later open a session. The account stores no plaintext password.

## Functional requirements

- FR-1. Registration requires name, email, and password, under BR-2. Birth date is optional and, when present, also follows BR-2.
- FR-2. The email is the login identifier and is unique after trim and casefold. Plus-tags and dots are kept.
- FR-3. The password is stored only as a hash. The hash never appears in a response, log, or error.

## Non-functional requirements

- NFR-1. Hashing is Argon2id or an equivalent strong password hash, as already required by spec.md §4.
- NFR-2. Registration does not open a session by itself unless a later accepted task says so. This task does not say so.

## Business rules

- BR-1. Email/password is the only registration method in V1. Google authentication is out of scope.
- BR-2. A password is 8 to 20 characters and contains at least one letter, one digit, and one special character. A special character is not a letter and not a digit. Birth date may be omitted. When it is sent, it is a real date, it is not after the registration date in `America/Sao_Paulo`, and it is at least 5 years before that date. Email follows trim and casefold, without stripping plus-tags or dots. Name is required after trim, 1–120 characters.

## Acceptance criteria

Password, birth date, email, and name follow BR-2.

- AC-1. Given a new registrant, when registration succeeds, then a user exists, the password is not stored in plaintext, and the response does not contain the password or the password hash.
- AC-2. Given an email that matches an existing account after the approved normalization, when a second registration uses it, then the registration is rejected and no second account is created.
- AC-3. Given a successful or rejected registration, when logs and the error body are inspected, then they contain no password or hash.

## Edge cases and exceptions

- Duplicate registration must not reveal more than the approved error shape (TASK-001). Whether the message may say that the email is taken is not specified. Until it is, use a generic conflict and do not confirm that an account exists. Decision: generic conflict for duplicates. Reason: spec.md §4 forbids exposing secrets and does not require an enumeration message; this is the safer reading of an unspecified message, and it is reversible if the human wants a specific sentence.

## Out of scope

- Login, refresh, and logout (TASK-005–007).
- Password change (TASK-008).
- Plan assignment UI (OQ-005, TASK-011).

## Open questions

None. Resolved 2026-12-13. See the Decisions section of `docs/backlog/OPEN_QUESTIONS.md`.
