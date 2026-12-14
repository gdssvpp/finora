# TASK-028 — Edit or cancel an expense

Origin: spec.md §6.2 | Epic: EP-06 | Status: Ready
Dependencies: TASK-025, TASK-026

## Context and objective

A permitted member can correct an expense or cancel it. Payment history is never overwritten by that edit or cancel.

## Functional requirements

- FR-1. Editable fields and the cancel outcome are only the approved edit and cancel rule.
- FR-2. Any edit records the last editor.
- FR-3. Existing payment events keep their amount, time, and identity.
- FR-4. The editor needs the expense-update capability in that household (OQ-010).

## Non-functional requirements

- NFR-1. If OQ-026 rebuilds unpaid installments, the parent and the new installment set commit in one transaction or not at all (same atomicity as TASK-026).
- NFR-2. The edit or cancel is audited (TASK-040).

## Business rules

- BR-1. Cancel is not physical deletion and is not, by itself, the 15-day soft-delete in TASK-036.
- BR-2. Closed-invoice immutability still holds if an edit would otherwise move a purchase on a closed invoice. OQ-026 must not be implemented in a way that rewrites a closed invoice. If the accepted edit would do that, stop and ask again.

## Acceptance criteria

- AC-1. Given an expense with a recorded payment, when an allowed edit from OQ-026 succeeds, then that payment's amount and time are unchanged.
- AC-2. Given a field OQ-026 does not allow in that situation, when the user submits it, then the stored expense is unchanged.
- AC-3. Given a cancel allowed by OQ-026, when it succeeds, then previously recorded payments remain readable and are not deleted or altered.
- AC-4. Given a user without update capability, when they edit or cancel, then the server rejects it.
- AC-5. Given a successful edit or cancel, when audit is inspected, then the event identifies actor, household, and expense.

## Edge cases and exceptions

- Editing inside an archived household is rejected (TASK-016).

## Out of scope

- Refunds to a bank.
- Rewriting closed invoices (forbidden).

## Open questions

- OQ-026 which fields can change, and what cancel does to unpaid installments.
- OQ-010 who may update.
