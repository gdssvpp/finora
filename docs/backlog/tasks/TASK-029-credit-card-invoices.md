# TASK-029 — Build credit-card invoices

Origin: spec.md §7.3, §7.4; data-model.md §6 | Epic: EP-07 | Status: Ready
Dependencies: TASK-021, TASK-022, TASK-026

## Context and objective

A credit-card purchase belongs to an invoice cycle computed from the purchase date and the card's closing and due days. A purchase on the closing day belongs to the next cycle. Once an invoice is closed, later card-setting changes do not rewrite it. Non-card expenses never enter a card cycle.

## Functional requirements

- FR-1. Creating a credit-card expense assigns each installment to the cycle given by the approved cycle rule.
- FR-2. The invoice stores the household, the card identity used at purchase time, cycle start, closing date, due date, total, status, and the configuration version that produced it.
- FR-3. The link between an installment and an invoice is kept. After the invoice is closed, that link is not silently moved.
- FR-4. Invoice total is the exact sum of the allocations on that invoice.
- FR-5. Debit, PIX, and cash expenses keep their own due dates and create no invoice.

## Non-functional requirements

- NFR-1. Assignment uses exact decimals (TASK-003).
- NFR-2. Month lengths and leap years follow OQ-017 under the approved cycle rule.
- NFR-3. The card reference remains understandable if the card is later unavailable or deleted (TASK-023).

## Business rules

- BR-1. Closed invoices are frozen with respect to later closing-day or due-day edits (TASK-024 performs the preview; this task guarantees the freeze).
- BR-2. An unpaid remainder is not automatically pushed into the next invoice (spec.md §7.4). That non-rollover rule is part of this task's invoice behavior and of TASK-032.
- BR-3. Status values include those in data-model.md §6: `OPEN`, `CLOSED`, `PARTIALLY_PAID`, `PAID`, as the domain requires. When a status changes because of a payment, TASK-030 owns the transition. This task creates the invoice as `OPEN` until it closes.

## Acceptance criteria

- AC-1. Given the approved cycle rule example (closing day 10, due day 17, purchase on the closing date), when a credit expense is recorded, then it is on the next cycle, not the cycle that closes that day.
- AC-2. Given a purchase strictly inside the current cycle under OQ-018, when it is recorded, then it is allocated to that cycle and the invoice total equals the allocated amounts exactly.
- AC-3. Given a PIX, cash, or debit expense, when it is recorded, then no credit-card invoice is created or changed.
- AC-4. Given a closed invoice, when the card's closing day later changes and is confirmed, then that closed invoice's dates, total, and allocations are unchanged.
- AC-5. Given an unpaid amount on a closed invoice, when the next cycle is created, then the unpaid amount is not copied into the next invoice as a new purchase.
- AC-6. Given a deleted card, when the historical invoice is read, then the card identity used for that invoice is still visible as history.

## Edge cases and exceptions

- Two purchases in the same cycle update one invoice total, not two unrelated totals for the same card, household, and cycle.
- A household-owned credit card and a personal credit card do not share an invoice.

## Out of scope

- Taking payment (TASK-030).
- The preview UI copy, beyond the facts TASK-024 must show.
- Interest.

## Open questions

None. Closing and due days are 1–31, clamped to the month's last day. A purchase on the effective closing date belongs to the next cycle. Example: closing day 10, due day 17; a purchase on 10 March closes 10 April and is due 17 April; a purchase on 9 March closes 10 March and is due 17 March. If the due day is after the closing day, the due date is in the closing month; otherwise it is in the following month. Equal days follow the otherwise case.
