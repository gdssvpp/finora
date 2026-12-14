# TASK-040 — Record immutable audit events

Origin: spec.md §8.4, §12; data-model.md §8; constitution.md §2 | Epic: EP-11 | Status: Ready
Dependencies: TASK-047, TASK-001

## Context and objective

Relevant business actions must remain traceable after the underlying record is gone. An audit event says who acted, what they did, and what it concerned. The application cannot edit or delete that event. Public-launch privacy review is OQ-034 and does not block this mechanism.

## Functional requirements

- FR-1. The product can append an audit event with: an actor snapshot sufficient to identify who acted, the action, the subject type, a subject snapshot sufficient to identify what it concerned, the UTC instant, a household snapshot when the action is household-scoped, and a correlation identifier when the request has one.
- FR-2. No application operation updates or deletes an audit event, including an operation by the household owner.
- FR-3. The event stays readable after the subject business row is purged. It does not depend only on a foreign key to a purgeable row.
- FR-4. Later tasks name the actions that must call this. This task provides the guarantee those tasks rely on.

## Non-functional requirements

- NFR-1. The event and its logs contain no password, access token, refresh token, cookie secret, CVV, or full card number.
- NFR-2. The event is not described as anonymous. Snapshots that identify a person are identifiable data (spec.md §8.4).
- NFR-3. Operational logs remain separate from audit events. Logs follow TASK-001 and spec.md §12.

## Business rules

- BR-1. Exact traceability is not weakened to make purge easier.
- BR-2. Which identifier columns survive account deletion for a public launch is OQ-034. Until that review, snapshots must still identify actor, action, and subject, and the product must not claim anonymity.

## Acceptance criteria

- AC-1. Given a test action recorded through this capability, when the event is read, then it shows the actor snapshot, the action, the subject type, the subject snapshot, and a UTC instant.
- AC-2. Given any authenticated user, including a household owner, when they try to edit or delete that event, then the operation is rejected and the stored event is unchanged.
- AC-3. Given the subject row has been physically removed, when the event is read, then actor, action, and subject are still identifiable from the snapshots.
- AC-4. Given the event payload and the request log, when they are inspected, then they contain no password, token, or secret.
- AC-5. Given the event is shown anywhere in the product, when copy is inspected, then it is not labeled anonymous.

## Edge cases and exceptions

- A household-scoped event without a household snapshot fails to record rather than storing a blank context. The business action that required it must fail with it (the caller's transaction), so there is no committed action without its audit event. Decision: audit write participates in the caller's transaction. Reason: spec.md §11 and constitution.md require traceability of the action that committed; a committed action with a lost audit event breaks that. Feature tasks that audit already require the event to exist after commit.

## Out of scope

- Who may read the trail (TASK-041).
- The legal basis for retention (OQ-034). Do not block this task on it. Do block a public launch on it.
- Inventing extra business actions. Each feature task lists its own.

## Open questions

OQ-034 blocks public launch only.
