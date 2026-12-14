# TASK-032 — Record a manual refinancing agreement

Origin: spec.md §7.4; data-model.md §6 | Epic: EP-07 | Status: Ready
Dependencies: TASK-030

## Context and objective

Refinancing in V1 is a manual agreement. The product does not calculate interest or rates and does not roll an unpaid balance into the next invoice. The agreement is not a new card purchase. Original balance, paid amount, pending amount, agreement amount, history, and payment dates stay available.

## Functional requirements

- FR-1. A permitted member can record an agreement against an existing invoice or debt, with the effect defined only by the approved agreement effect.
- FR-2. The agreement stores the original balance snapshot, the agreed amount, the amount paid, the amount remaining, and the actor and timestamps.
- FR-3. Payments already on the invoice stay unchanged.
- FR-4. No interest, fee, or automatic next-invoice purchase is created.

## Non-functional requirements

- NFR-1. Recording the agreement and the balance effect from OQ-028 commit together or not at all.
- NFR-2. The agreement is audited (TASK-040).
- NFR-3. Who may record it is a user who may create payments, unless OQ-028 replaces that.

## Business rules

- BR-1. The agreement is not an expense and not an installment purchase.
- BR-2. Historical payment dates are not rewritten.

## Acceptance criteria

- AC-1. Given an invoice with a remaining balance, when a permitted member records an agreement under OQ-028, then the snapshot fields match that answer and prior payments are unchanged.
- AC-2. Given that agreement, when invoices are listed, then no new card purchase and no new installment exist because of it.
- AC-3. Given a later cycle, when it is built, then the refinanced remainder was not copied in as an automatic purchase (same non-rollover rule as TASK-029).
- AC-4. Given a user who may not create payments, when they record an agreement, then nothing is stored.
- AC-5. Given any stored monetary field on the agreement, when it is read back, then it is an exact decimal.

## Edge cases and exceptions

- An agreement amount is still manual. The product does not propose a rate.

## Out of scope

- Automatic interest, fees, or a generated repayment schedule.
- Bank negotiation.

## Open questions

- OQ-028 what happens to the invoice remaining balance when the agreement is recorded.
