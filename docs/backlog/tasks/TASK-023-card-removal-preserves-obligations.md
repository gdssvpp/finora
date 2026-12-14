# TASK-023 — Card removal preserves obligations

Origin: spec.md §7.2, §7.4 | Epic: EP-05 | Status: Ready
Dependencies: TASK-020, TASK-021, TASK-026

## Context and objective

Deleting or deactivating a card, personal or household-owned, stops future use and future sharing. It does not cancel installments or invoice obligations and does not erase history.

## Functional requirements

- FR-1. After a personal card is deleted, it cannot be used for a new purchase and cannot be newly shared. Historical references remain.
- FR-2. The same preservation applies to a household-owned card.
- FR-3. Installments that already exist keep their amounts, dates, and payment state.

## Non-functional requirements

- NFR-1. No historical payment is rewritten because a card was deleted.
- NFR-2. Closed invoices are not reopened or recalculated because a card was deleted (spec.md §7.3).

## Business rules

- BR-1. The baseline example is normative: a BRL 100 purchase in two installments still has two BRL 50 obligations after the card is deleted.
- BR-2. "Deleted" is a lifecycle state. It is not the 15-day soft-delete of expenses (TASK-036) and it is not an invitation to drop foreign keys that history needs.

## Acceptance criteria

- AC-1. Given a BRL 100.00 credit purchase in two installments of BRL 50.00, when the card is deleted, then both installments still exist with those amounts and the purchase total is unchanged.
- AC-2. Given that deleted card, when a member tries to create a new expense with it, then the create is rejected.
- AC-3. Given a deleted personal card, when the owner tries to make it available in a household, then the new availability is rejected.
- AC-4. Given a payment already recorded on one installment, when the card is deleted, then that payment's amount and time are unchanged.
- AC-5. Given a household-owned card with the same purchase pattern, when it is deactivated or deleted, then AC-1 and AC-2 hold the same way.

## Edge cases and exceptions

- A future unpaid installment remains an obligation. It is not auto-canceled and not auto-moved to another card.

## Out of scope

- Refinancing (TASK-032).
- Physical purge of financial rows.

## Open questions

None.
