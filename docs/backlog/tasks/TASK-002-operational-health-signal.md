# TASK-002 — Operational health signal

Origin: spec.md §12 | Epic: EP-01 | Status: Ready
Dependencies: TASK-047

## Context and objective

Operators need a way to see that the process can serve traffic. The signal is diagnostic only and must not leak secrets or personal data.

## Functional requirements

- FR-1. A documented health operation reports whether the process is up.
- FR-2. The published API contract records the operation's path, authentication expectation, and response.

## Non-functional requirements

- NFR-1. The response and its logs contain no passwords, tokens, cookies, secrets, connection strings, or personal or financial data.
- NFR-2. The operation does not require a household context.

## Business rules

- BR-1. Health is not a financial operation and does not create or change domain data.

## Acceptance criteria

- AC-1. Given a running process that is able to serve, when the documented health operation is called, then the response indicates success.
- AC-2. Given that response and the logs for the call, when they are inspected, then they contain no secret, token, connection string, or personal data.
- AC-3. Given the published API contract, when a reader looks up health, then the path and the success response match AC-1.

## Edge cases and exceptions

- This task does not define a dependency check beyond process liveness. If a later operational need adds a dependency check, it still must not return secrets.

## Out of scope

- Business metrics, dashboards, and audit events.
- Public-launch monitoring product.

## Open questions

None.
