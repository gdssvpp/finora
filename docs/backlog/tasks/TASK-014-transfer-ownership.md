# TASK-014 — Transfer ownership

Origin: spec.md §5.3 | Epic: EP-03 | Status: Ready
Dependencies: TASK-010


## Context and objective

Ownership moves in one step. The new owner becomes the administrator. The previous owner becomes a member and loses owner-only rights. The household is never without an administrator.

## Functional requirements

- FR-1. Only the current OWNER can transfer ownership.
- FR-2. The transfer is atomic: either the roles swap as specified or nothing changes.
- FR-3. After the transfer, the previous owner is MEMBER and no longer has owner-only rights. The new owner may later grant capabilities (TASK-013).
- FR-4. The transfer is audited (TASK-040).

## Non-functional requirements

- NFR-1. A partial role update must not be visible. Two owners, or zero owners, must not be the committed result.

## Business rules

- BR-1. Eligible targets are defined only by an active MEMBER of that same household, and not the current owner.
- BR-2. The previous owner's personal cards are not transferred by this action (spec.md §7.2, §8.5). Card availability when someone leaves is TASK-015 and TASK-023.

## Acceptance criteria

- AC-1. Given an owner and an eligible target from OQ-011, when the owner transfers, then the target is the only OWNER, the previous owner is MEMBER, and owner-only actions fail for the previous owner.
- AC-2. Given a member who is not the owner, when they attempt a transfer, then it is rejected and roles stay the same.
- AC-3. Given a failure during the transfer, when it aborts, then the original owner is still the only OWNER.
- AC-4. Given a successful transfer, when audit is read by someone allowed to see it, then the event identifies the actor, the household, and the ownership change.
- AC-5. Given an ineligible target, when a transfer is attempted, then roles do not change.

## Edge cases and exceptions

- Transferring to yourself is not a change of administrator. Treat it as ineligible unless OQ-011 says otherwise.

## Out of scope

- Leaving the household (TASK-015).
- Billing or plan changes.

## Open questions

- OQ-011 who may receive ownership.
