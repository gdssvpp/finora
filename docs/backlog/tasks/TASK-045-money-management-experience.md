# TASK-045 — Categories, cards, expenses, and payments experience

Origin: spec.md §6, §7, §13 | Epic: EP-12 | Status: Ready
Dependencies: TASK-025, TASK-026, TASK-030, TASK-042

## Context and objective

Web and Mobile let a permitted member manage categories, cards, expenses, installments, and invoice payments. The screens follow the server. They do not reimplement installment math, cycle assignment, or permissions.

## Functional requirements

- FR-1. The user can do, on both platforms, the flows that TASK-018 through TASK-032 make Ready: categories, personal and household cards, availability, cycle preview and confirm, expenses, installments, duplicate warning, edit or cancel, invoices, payments, anticipation, and refinancing.
- FR-2. A duplicate warning offers continue and cancel and is not shown as a hard error that forbids continue (TASK-027).
- FR-3. An invoice shows total, amount paid, and remaining balance (spec.md §7.4).
- FR-4. A cycle change shows the preview and does not apply it until the user confirms (TASK-024).
- FR-5. After a successful mutation, the screen shows the server's new state.

## Non-functional requirements

- NFR-1. Amount entry does not use a binary floating-point control that can change 0.10. What is submitted is the exact decimal the user entered, within OQ-021.
- NFR-2. No screen asks for a full card number, CVV, or PIN.
- NFR-3. No receipt upload control exists.
- NFR-4. Lists that can grow are paged the way the API pages them. The client does not invent a filter the API does not support.
- NFR-5. Long saves show progress and do not look frozen.

## Business rules

- BR-1. Client-side validation may help the user, but a server rejection wins.
- BR-2. Personal-card edit controls are shown only for the card owner. If a co-member reaches the action anyway, the server rejection stands (TASK-020).
- BR-3. Deleting a card in the UI does not offer to erase existing installments (TASK-023).

## Acceptance criteria

- AC-1. Given a permitted member, when they record a one-shot expense and an installment purchase on Web and on a mobile viewport, then the totals shown match the server, including an exact cent remainder from OQ-022.
- AC-2. Given a duplicate candidate, when they submit, then they can continue or cancel, and continue results in a saved expense.
- AC-3. Given an invoice with a partial payment, when they open it, then total, paid, and remaining are all visible and match the server.
- AC-4. Given a closing-day change, when they preview and then dismiss, then the server state is unchanged. When they confirm, then the screen matches the confirmed server state and closed invoices on screen did not change totals.
- AC-5. Given a card delete, when it succeeds, then a historical two-installment purchase is still visible with its original amounts.
- AC-6. Given the screens, when they are inspected, then there is no receipt upload, no full card number field, and no fake expense presented as real.

## Edge cases and exceptions

- An archived household shows finances as read-only.
- A `Cartão Inválido` or `Sem Categoria` value, once those tasks exist, is visibly editable toward a real value and is not offered as a normal choice for a brand-new manual expense unless the accepted OQ says so.

## Out of scope

- Dashboard charts (TASK-046).
- Bank payment initiation.
- Offline writes.

## Open questions

None of its own. It inherits open questions from the money tasks.
