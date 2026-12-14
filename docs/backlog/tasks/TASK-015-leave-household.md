# TASK-015 — Leave a household

Origin: spec.md §5.2, §7.2 | Epic: EP-03 | Status: Ready
Dependencies: TASK-010, TASK-014


## Context and objective

A person can stop participating in a household without deleting the household's financial records. An owner of a shared household must hand over ownership first. What the sole member does is OQ-012.

## Functional requirements

- FR-1. A MEMBER can leave. Their membership ends. Expenses, payments, and other household records remain.
- FR-2. An OWNER who shares the household with someone else cannot leave until ownership has been transferred (TASK-014).
- FR-3. The sole-member case follows only archiving the household.
- FR-4. If the person who leaves owns a personal card that was available in the household, that card becomes unavailable for new use there. Existing expenses, installments, invoices, and payment obligations remain (spec.md §7.2).

## Non-functional requirements

- NFR-1. Leave is authorized on the server. Another member cannot force this task's leave action unless a later accepted rule says so. the approved capability table's suggestion includes removal under `MEMBER_MANAGE`; that is a different action and is not this task.

## Business rules

- BR-1. Leaving does not silently delete household financial data.
- BR-2. The household must still have an administrator after a leave that is not the archive-the-only-household case.

## Acceptance criteria

- AC-1. Given a MEMBER, when they leave, then they can no longer read the household and existing financial records are still there for remaining members.
- AC-2. Given an OWNER who is not alone, when they try to leave without transferring, then the leave is rejected and they remain OWNER.
- AC-3. Given that owner after a successful transfer, when they leave as a member, then the new owner remains OWNER.
- AC-4. Given a personal card that was available in the household, when its owner leaves, then new expenses in that household cannot use the card, and an existing installment obligation is unchanged.
- AC-5. Given the sole-member scenario in archiving the household, when they leave, then the outcome matches that answer and financial data is not hard-deleted by the leave itself.

## Edge cases and exceptions

- Account deletion is TASK-037 and can also end membership. Do not merge the two flows in this task.

## Out of scope

- Archive expiry and purge (TASK-038).
- Removing another person via `MEMBER_MANAGE` (TASK-013 once OQ-010 is accepted).

## Open questions

- OQ-012 what the only member is allowed to do.
