# TASK-024 — Change a credit card's closing and due days

Origin: spec.md §7.3 | Epic: EP-05 | Status: Ready
Dependencies: TASK-020, TASK-029

## Context and objective

Changing a credit card's closing day or due day can move unpaid future cycles. The user must see a preview and confirm. Closed invoices stay frozen. The change is all-or-nothing, and the previous configuration remains in history.

## Functional requirements

- FR-1. Only the person who may edit that card's master data can start a change. For a personal card that is the card owner (spec.md §7.2). For a household card that is a user with household card-management, at minimum the household OWNER (TASK-021).
- FR-2. Before anything is saved, the product shows a preview of affected purchases and installments and the old and new totals.
- FR-3. Nothing about open cycles changes until the user confirms.
- FR-4. On confirm, future invoices may be recalculated. Closed invoices stay as they were, including their totals and allocations.
- FR-5. The previous closing day, due day, and the moment of the change are retained so later reads can see which configuration produced a closed invoice.
- FR-6. Confirmation is atomic. A failure leaves the previous configuration and the previous open cycles in place.

## Non-functional requirements

- NFR-1. The preview uses the cycle rules from the approved cycle rule. It does not invent a second algorithm.
- NFR-2. The change is audited (TASK-040).

## Business rules

- BR-1. A purchase already on a closed invoice is not moved.
- BR-2. Ordinary non-card expenses are outside this task.
- BR-3. Debit cards have no cycle to change (OQ-017).

## Acceptance criteria

- AC-1. Given a credit card with open and closed cycles, when an authorized user requests a new closing day or due day, then they receive old and new totals and the list of affected open items, and no total has been saved yet.
- AC-2. Given that preview, when they cancel, then configuration and invoices are unchanged.
- AC-3. Given that preview, when they confirm, then closed invoices are byte-for-cycle unchanged, future assignments match OQ-018, and the previous configuration is still recoverable from history.
- AC-4. Given a failure after confirm has started, when the operation ends, then either the full new configuration is in effect or the previous one is. Not a mix.
- AC-5. Given a user who may not edit the card, when they request a preview or a confirm, then the server rejects it and nothing changes.

## Edge cases and exceptions

- Month length and leap days follow OQ-017. The preview and the confirm must use the same effective dates.

## Out of scope

- The initial assignment of a purchase to a cycle (TASK-029).
- Refinancing (TASK-032).

## Open questions

- OQ-017 valid days.
- OQ-018 cycle and due-date algorithm. Preview math waits on it.
