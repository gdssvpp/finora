# TASK-031 — Anticipate installments

Origin: spec.md §7.4 | Epic: EP-07 | Status: Ready
Dependencies: TASK-026, TASK-030

## Context and objective

A permitted member can pay future installments early. The original purchase and the original schedule stay in history. Anticipated installments are marked from the payment record. They are not deleted and not rewritten as a different purchase.

## Functional requirements

- FR-1. Anticipation creates a payment record and marks the selected future installment paid/anticipated, using the status names from the accepted the approved status model.
- FR-2. The parent purchase, the installment count, and the original due dates remain readable.
- FR-3. Installments that were not selected stay on their original state and dates.
- FR-4. The actor and the payment instant are stored.

## Non-functional requirements

- NFR-1. The payment and the installment status update commit together or not at all.
- NFR-2. Anticipation is audited (TASK-040).
- NFR-3. It is distinct from refinancing (TASK-032) and from a new card purchase.

## Business rules

- BR-1. If the approved status model limits installment settlement to the full installment amount, a partial anticipation of one installment is rejected.
- BR-2. Anticipation does not move unpaid siblings onto the next invoice by itself, and does not erase them.

## Acceptance criteria

- AC-1. Given a future unpaid installment, when a permitted member anticipates it for its full amount, then a payment exists, the installment is marked with the approved anticipated state, and the original due date is still visible.
- AC-2. Given sibling installments, when one is anticipated, then the siblings keep their amounts, numbers, and unpaid state.
- AC-3. Given the parent expense, when an installment is anticipated, then the parent total and the installment count are unchanged.
- AC-4. Given an amount other than the full installment, when the approved status model forbids partial installment payment, then nothing is stored.
- AC-5. Given a failure while writing the payment or the status, when the operation ends, then the installment is still unpaid and no payment exists.

## Edge cases and exceptions

- Anticipating an already paid installment is rejected.
- A deleted card does not remove the ability to settle an existing obligation (TASK-023), nor does it cancel the installment.

## Out of scope

- Interest or a discount for paying early. None is specified. Do not calculate one.
- Bank-side settlement.

## Open questions

- the approved status model status names and whether a partial installment payment can exist.
