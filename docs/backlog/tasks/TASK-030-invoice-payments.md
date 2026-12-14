# TASK-030 — Pay a credit-card invoice

Origin: spec.md §7.4, §11; data-model.md §6 | Epic: EP-07 | Status: Ready
Dependencies: TASK-029

## Context and objective

A permitted member can pay a credit-card invoice in full or in part. The invoice shows total, amount paid, and remaining balance. Payment history is append-only. Submitting the same payment twice must not apply the money twice.

## Functional requirements

- FR-1. A payment records amount, the UTC instant it was paid, the actor, and the invoice it applies to.
- FR-2. Partial payments are allowed on invoices. The remaining balance is total minus the sum of payments, using exact decimals, and is never negative.
- FR-3. A payment that would exceed the remaining balance is rejected and stores nothing.
- FR-4. When the remaining balance becomes zero, the invoice is `PAID`. When it is still above zero after at least one payment, it is `PARTIALLY_PAID`. `OPEN` and `CLOSED` distinctions from TASK-029 remain: a payment does not reopen a closed cycle's composition.
- FR-5. The client sends an idempotency key with the invoice payment. The same key, actor, invoice, and amount returns the original payment and does not move money again. The same key with a different invoice or amount is rejected. A different key is a different payment. This is not the duplicate-expense warning.
- FR-6. Paying an invoice does not delete or rewrite earlier payment events.

## Non-functional requirements

- NFR-1. The payment insert and the invoice balance update commit together or not at all.
- NFR-2. The server checks household and payment-create capability (OQ-010).
- NFR-3. The payment is audited (TASK-040).

## Business rules

- BR-1. An invoice payment is not a new card purchase and does not create a new expense.
- BR-2. If the approved status model says installments are paid only in full, this task must not record a partial payment against a single installment. Partial applies to the invoice.
- BR-3. Duplicate-expense warnings do not apply to payments.

## Acceptance criteria

- AC-1. Given an invoice with a remaining balance, when a permitted member pays less than that balance, then one payment is stored, paid amount and remaining balance are exact, and the invoice is `PARTIALLY_PAID`.
- AC-2. Given a remaining balance, when they pay exactly that balance, then the invoice is `PAID` and the remaining balance is 0.00.
- AC-3. Given a payment larger than the remaining balance, when they submit it, then no payment is stored and the balance is unchanged.
- AC-4. Given the same idempotency identity from OQ-027 submitted twice, when both complete, then one payment exists and the balance moved once.
- AC-5. Given an earlier payment, when a later payment is added, then the earlier amount and time are unchanged.
- AC-6. Given a user without permission, when they pay, then nothing is stored.

## Edge cases and exceptions

- Two different idempotency identities are two payments if both fit in the remaining balance.
- A zero or negative amount is rejected (minimum 0.01 once OQ-021 is accepted).

## Out of scope

- Initiating a payment at a bank or card network.
- Anticipation of future installments (TASK-031).
- Refinancing (TASK-032).

## Open questions

- the approved status model confirms partial payments are invoice-level.
- OQ-021 minimum and scale for the payment amount.
- OQ-027 the idempotency contract.
- OQ-010 who may create a payment.
