# TASK-001 — Standardized API error responses

Origin: spec.md §3.4, §12 | Epic: EP-01 | Status: Ready
Dependencies: TASK-047

## Context and objective

Every API failure the product returns must be safe and predictable, so clients and QA can rely on one shape. The caller learns what failed without receiving internals or secrets.

## Functional requirements

- FR-1. Every error response includes a stable machine-readable code, a safe message, and a correlation identifier.
- FR-2. When the failure is invalid input, the response also includes which field failed and a safe field message.
- FR-3. Authentication failure, permission failure, missing resource, conflict, and unexpected failure are distinguishable by HTTP status and code.

## Non-functional requirements

- NFR-1. The body and logs for the failure must not contain stack traces, SQL, internal paths, passwords, access tokens, refresh tokens, cookies, or secrets.
- NFR-2. Unexpected failures still use this shape. The correlation identifier is the same value an operator can find in the structured log for that request.

## Business rules

- BR-1. Safe messages do not reveal whether an account exists except where a later task explicitly requires that disclosure. This task does not add that disclosure.
- BR-2. Decision: the initial stable codes are `VALIDATION_ERROR` (400), `UNAUTHENTICATED` (401), `FORBIDDEN` (403), `NOT_FOUND` (404), `CONFLICT` (409), and `INTERNAL_ERROR` (500). Reason: the baseline requires a stable code, and QA needs values to assert. Later tasks may add more specific codes without changing this shape.

## Acceptance criteria

- AC-1. Given an invalid field, when the client submits it, then the response status is 400, the code is `VALIDATION_ERROR`, the body names the field, and it includes a correlation identifier.
- AC-2. Given a request with no valid authentication where authentication is required, when the client calls the operation, then the status is 401 and the code is `UNAUTHENTICATED`.
- AC-3. Given an authenticated caller who is not allowed to perform the operation, when they call it, then the status is 403 and the code is `FORBIDDEN`.
- AC-4. Given a missing resource, when the client requests it, then the status is 404 and the code is `NOT_FOUND`.
- AC-5. Given a conflict with current state, when the client submits the change, then the status is 409 and the code is `CONFLICT`.
- AC-6. Given an unexpected failure, when it occurs, then the status is 500, the code is `INTERNAL_ERROR`, and the body has no stack trace, SQL, or internal path.
- AC-7. Given any error in AC-1 through AC-6, when the response is produced, then logs for that request do not contain a password, access token, refresh token, or secret.

## Edge cases and exceptions

- Unknown routes use the same error shape.
- Field-level details are omitted when the failure is not a field validation.

## Out of scope

- Feature-specific codes such as a full household (TASK-012).
- Choosing a web framework or a documentation library.

## Open questions

None.
