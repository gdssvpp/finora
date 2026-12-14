# TASK-016 — Archive and reactivate a household

Origin: spec.md §5.2, §8.3 | Epic: EP-03 | Status: Ready
Dependencies: TASK-010, TASK-011


## Context and objective

Archiving a household makes it read-only and starts a recovery window. During that window it can be viewed and reactivated if the user's plan has room. It does not count toward plan limits while archived. What happens after the window is TASK-038.

## Functional requirements

- FR-1. An authorized archive sets the household to `ARCHIVED`, records the archive instant, and makes financial mutations fail. No new expenses, members, or other financial changes.
- FR-2. During the recovery window the household can still be viewed by its members, and import is allowed only as defined in TASK-039.
- FR-3. Reactivation during the window returns it to `ACTIVE` only when the acting user's current plan has capacity (TASK-011). Archived households do not count toward limits, so reactivation is what consumes the slot.
- FR-4. The window length is 15 × 24 hours from the stored UTC instant.

## Non-functional requirements

- NFR-1. Read-only is enforced on the server, including direct API calls.
- NFR-2. Archive and reactivation are audited (TASK-040).

## Business rules

- BR-1. Archive does not delete financial data.
- BR-2. Billing, account, downgrade, and recovery flows stay reachable even when the user is over a limit (spec.md §5.2). Ordinary creates that need a free slot do not.
- BR-3. Only the OWNER may archive. Only the OWNER may reactivate, and only when their plan has capacity. A MEMBER cannot archive or reactivate.

## Acceptance criteria

- AC-1. Given an active household and a person the accepted actor rule allows, when they archive it, then its status is `ARCHIVED`, members can still view it inside the recovery window, and a new expense or new member is rejected.
- AC-2. Given an archived household inside the window and a user whose plan has a free slot, when they reactivate it, then it is `ACTIVE` and counts toward their limits again.
- AC-3. Given an archived household inside the window and a user whose plan has no free slot, when they try to reactivate it, then it stays archived and no financial data is deleted.
- AC-4. Given an archived household, when plan limits are calculated, then it is not counted.
- AC-5. Given the window of 15 × 24 hours from the stored UTC instant has elapsed, when someone tries to reactivate or mutate it, then this task does not grant access. Expiry denial is TASK-038.

## Edge cases and exceptions

- A second archive is meaningless while already archived. Reject it without moving the original archive instant.

## Out of scope

- Physical deletion and the anonymized summary (TASK-038).
- The 15-day purge of soft-deleted expenses (TASK-036).

## Open questions

None. The window is 15 × 24 hours from the stored UTC instant. The actor is BR-3.
