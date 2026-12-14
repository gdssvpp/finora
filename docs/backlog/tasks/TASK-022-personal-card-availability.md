# TASK-022 — Control personal-card availability

Origin: spec.md §7.1, §7.2; data-model.md §4 | Epic: EP-05 | Status: Ready
Dependencies: TASK-010, TASK-020


## Context and objective

The owner of a personal card chooses the households where that card may be used for new purchases. Availability is an association to the same card, not a second copy of the card.

## Functional requirements

- FR-1. Only the personal card's owner can make it available or unavailable in a household.
- FR-2. Availability requires the owner to be a member of that household.
- FR-3. Removing availability stops new use in that household and does not change existing expenses, installments, invoices, or payment obligations.
- FR-4. The household sees the available card as the same personal card, not as a household-owned card.

## Non-functional requirements

- NFR-1. A household member with generic card-management cannot change this association.
- NFR-2. Server-side checks apply on both the availability change and on later expense creation.

## Business rules

- BR-1. One personal card may be available in more than one household the owner belongs to.
- BR-2. Ending availability is not deletion of the master card (TASK-020, TASK-023).

## Acceptance criteria

- AC-1. Given the card owner and a household they belong to, when they mark the card available, then members of that household can select it for a new eligible expense and the personal registry still has a single card record.
- AC-2. Given a co-member who does not own the card, when they try to change availability, then the server rejects it.
- AC-3. Given an existing expense that used the card, when the owner removes availability, then the expense, its installments, and its payments are unchanged, and a new expense in that household cannot select the card.
- AC-4. Given a household the owner does not belong to, when they try to mark the card available there, then the association is not created.
- AC-5. Given availability in two households, when it is removed in one, then the other household can still use the card for new expenses.

## Edge cases and exceptions

- If the owner leaves the household, unavailability for new use is TASK-015. This task covers the owner's explicit availability switch.

## Out of scope

- Copying card numbers or creating a duplicate card row per household.
- Invoice rebuilds. Removing availability must not rebuild history.

## Open questions

None in this task. It waits only on TASK-020.
