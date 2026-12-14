# TASK-026 — Record an installment purchase

Origin: spec.md §6.2, §7.4, §11; data-model.md §5 | Epic: EP-06 | Status: Ready
Dependencies: TASK-025

## Context and objective

A multi-installment purchase is one parent expense plus its installments, written together. The installment amounts sum exactly to the total. Paying one installment does not pay the others.

## Functional requirements

- FR-1. A one-shot expense has no installment rows. A credit-card installment purchase has 2 to 48 installments, including Moradia and Veículo. A non-credit installment purchase is allowed only for Moradia or Veículo, from 2 to 500. Every other category is one-shot only.
- FR-2. The parent and every installment are created in one transaction. If installment creation fails, the parent is not persisted.
- FR-3. Amounts follow giving each extra cent to the earliest installments so the sum equals the total exactly.
- FR-4. Each installment has its own number, amount, due date, and payment state. Numbers are unique inside the expense.
- FR-5. The purchase is presented with both the total and the installment count.

## Non-functional requirements

- NFR-1. A one-shot expense (TASK-025) does not gain installment rows.
- NFR-2. Money stays exact decimal (TASK-003).

## Business rules

- BR-1. Installment payment states are independent.
- BR-2. New installments start unpaid (`PENDING` until the approved status model names the initial state; the parent still starts as `PENDING`).
- BR-3. Each installment stores a due date. Non-card dates follow installment 1 on the given due date and each later non-card installment one calendar month later. Credit-card dates follow TASK-029 under the approved cycle rule.

## Acceptance criteria

- AC-1. Given a permitted member and a count allowed by OQ-023, when they save a purchase, then one parent and that many installments exist and the sum of installment amounts equals the parent total exactly.
- AC-2. Given the cent remainder case defined by OQ-022, when the amounts are read, then they match that distribution and no rounding drift remains.
- AC-3. Given a failure while writing an installment, when the operation ends, then neither the parent nor any of its installments remain.
- AC-4. Given a count outside OQ-023, when they submit, then nothing is stored.
- AC-5. Given two installments, when one is later paid, then the other remains unpaid. The payment action itself is TASK-030 or TASK-031; this criterion is the independence rule those tasks must not break.
- AC-6. Given a one-shot expense, when it is read, then it has no installment rows.

## Edge cases and exceptions

- The baseline example of BRL 100.00 in two installments is BRL 50.00 and BRL 50.00. Any remainder rule must still produce that result.

## Out of scope

- Invoice cycle assignment (TASK-029).
- Anticipation (TASK-031).
- Automatically charging a card.

## Open questions

None. Counts are FR-1. Extra cents go to the earliest installments: 100.00 in 3 is 33.34, 33.33, 33.33. Non-card installment 1 uses the given due date; each next one is one calendar month later, clamped to the last day. Credit-card dates follow the cycle in TASK-029. New installments start as `PENDING`.
