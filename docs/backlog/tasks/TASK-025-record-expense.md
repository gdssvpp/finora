# TASK-025 — Record a household expense

Origin: spec.md §6.2; data-model.md §5 | Epic: EP-06 | Status: Ready
Dependencies: TASK-010, TASK-013, TASK-018, TASK-022


## Context and objective

A permitted member records an expense in one household. It starts as `PENDING`, uses exact money, and points at a category in that household. Card use must match the payment method. Installment purchases are TASK-026. The duplicate warning is TASK-027.

## Functional requirements

- FR-1. The expense stores household, description, total amount, payment method, category, optional card, creator, and due date when the method uses one.
- FR-2. Description is required. Amount is at least BRL 0.01 and otherwise follows scale 2, no rounding, maximum 999999999.99.
- FR-3. New expenses start as `PENDING`.
- FR-4. The category is a default or a custom category of the same household. `Sem Categoria` follows OQ-015 and is not a general manual choice unless that answer says so.
- FR-5. Methods and card compatibility follow PIX, cash, credit card, or debit card.
- FR-6. The card, when present, must be eligible in that household at recording time: a household-owned card, or a personal card currently available there, of the required type, not deleted, and not expired.

## Non-functional requirements

- NFR-1. The server checks household membership and the expense-create capability. The capability list is OQ-010.
- NFR-2. Money follows TASK-003. No binary floating point.
- NFR-3. An archived household rejects the create (TASK-016).

## Business rules

- BR-1. The expense belongs to the household, not to the device and not only to the creator.
- BR-2. Creator and last editor are tracked. On create they are the same person.
- BR-3. `FIXED` / `VARIABLE` is not a V1 field unless the approved status model is answered to keep it. The suggestion in the approved status model drops it.
- BR-4. Recording does not overwrite any payment. A new expense has none.

## Acceptance criteria

- AC-1. Given a permitted member and a valid category and method, when they record an amount of at least 0.01 with a description, then the expense is `PENDING` in that household and names them as creator.
- AC-2. Given a missing description or an amount below 0.01 or a scale rejected by the scale-2 rule, when they submit, then nothing is stored.
- AC-3. Given PIX or cash, once those methods are accepted, when they submit a card reference, then the expense is rejected.
- AC-4. Given a credit-card method, when the card is not an eligible credit card in that household, then the expense is rejected. The debit case matches with a debit card.
- AC-5. Given a category from another household, when they submit it, then the expense is rejected.
- AC-6. Given a non-member or a member without create capability, when they submit, then the server rejects it.
- AC-7. Given an archived household, when they submit, then nothing is stored.

## Edge cases and exceptions

- Duplicate detection must not be the reason for AC-2. A possible duplicate is TASK-027 and must not, by itself, be a hard reject.
- Import fallback categories are TASK-039, not this create path.

## Out of scope

- Installment rows (TASK-026).
- Payments (TASK-030).
- Receipt attachments.

## Open questions

- OQ-010 who may create an expense.
- OQ-015 whether manual create can use `Sem Categoria`.
- OQ-019 the method list.
- the approved status model statuses and whether `FIXED` / `VARIABLE` exists.
- OQ-021 scale and maximum.
