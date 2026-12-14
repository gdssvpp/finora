# TASK-017 — Regularize households on downgrade

Origin: spec.md §5.2 | Epic: EP-03 | Status: Blocked
Dependencies: TASK-011, TASK-014, TASK-016
Blocked by: deferred until an approved in-app plan change

Not in this version. The plan enum changes only by a direct database update from the human operator. Do not build an in-app downgrade or plan-change flow.

## Context and objective

When a user's plan shrinks, they choose which households to keep so owned, joined, and total counts fit the new limits. Shared households are not abandoned without a new owner. Financial data is not silently deleted.

## Functional requirements

- FR-1. A downgrade that leaves the user over a limit does not delete households or their finances. The user must choose what to retain.
- FR-2. While they are over the limit, ordinary operations that need free capacity stay restricted. Account, downgrade, and recovery flows stay available.
- FR-3. A shared household they would leave must have ownership transferred first (TASK-014). A household with no other member may be archived (TASK-016) instead of deleted.
- FR-4. After regularization, owned, joined, and total counts fit the new plan. Archived households are not counted.

## Non-functional requirements

- NFR-1. The server rejects a "finished downgrade" state that is still over the limit.
- NFR-2. No charge or billing provider is part of this task.

## Business rules

- BR-1. The trigger that changes the plan exists only if OQ-005 says plan changes exist in V1. If the accepted answer is "Free only, no plan changes," this task stays out of implementation.
- BR-2. Retained data stays readable according to the household's status. Archiving is read-only, not deletion.

## Acceptance criteria

- AC-1. Given a user moved to a lower plan with too many active households, when the downgrade is applied, then no household or expense is deleted and ordinary creates or joins are rejected until they are within the limits.
- AC-2. Given that user, when they archive or transfer until owned, joined, and total fit the new plan, then ordinary operations that the new plan allows succeed again.
- AC-3. Given a shared household they will not keep, when they try to drop it without transferring ownership, then the drop is rejected.
- AC-4. Given a household whose only member is them, when they choose not to keep it, then it is archived and its finances are not hard-deleted by this task.
- AC-5. Given they are over the limit, when they open the downgrade or recovery flow, then that flow itself is still available.

## Edge cases and exceptions

- Choosing to keep an already archived household does not make it active. Reactivation is TASK-016 and still needs a free slot.

## Out of scope

- Subscription billing, prices, and payment providers.
- Inventing a plan-change trigger if OQ-005 says there is none.

## Open questions

- OQ-005 whether a plan can change in V1 and how.
