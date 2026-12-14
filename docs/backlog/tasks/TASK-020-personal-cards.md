# TASK-020 — Register a personal card

Origin: spec.md §7.1, §7.2; data-model.md §4 | Epic: EP-05 | Status: Ready
Dependencies: TASK-004


## Context and objective

A user keeps a personal card registry. Those cards are theirs, not the household's. They may later be made available in households (TASK-022). The product never stores a full card number, CVV, PIN, or card credential.

## Functional requirements

- FR-1. The owner can create, view, edit, and delete cards in their own registry.
- FR-2. A card has a name, a type of `CREDIT` or `DEBIT`, the last 4 digits, an expiration date, and a lifecycle status. The full card number, CVV, and PIN are never collected or stored.
- FR-3. A credit card has a closing day and a due day, integers 1 through 31 clamped to the month's last day, and an optional credit limit with scale 2, no rounding, and a maximum of 999999999.99.
- FR-6. The card is expired starting the calendar day after its expiration date in `America/Sao_Paulo`. An expired card cannot be selected for a new purchase. Existing obligations remain.
- FR-4. A debit card has no closing day, due day, or credit limit.
- FR-5. Another user cannot edit or delete this master record, including a household member with generic card-management rights.

## Non-functional requirements

- NFR-1. Responses and logs never contain a PAN, CVV, PIN, or credential. The product does not ask for them.
- NFR-2. Delete here means the card lifecycle in spec.md §7.2: new use and new sharing stop. It does not erase historical obligations (TASK-023).

## Business rules

- BR-1. A personal card is not created as a household-owned card and does not appear as one.
- BR-2. Only the personal card's owner edits the master record.

## Acceptance criteria

- AC-1. Given a user, when they register a debit card with a name, then it appears only in their registry and has no cycle fields.
- AC-2. Given a user, when they register a credit card with a closing day and due day allowed by OQ-017, then those days are stored. A value outside that answer is rejected.
- AC-3. Given a credit limit, when it is provided, then it uses the exact decimal rules of TASK-003 and the scale from the scale-2 rule. When it is omitted, the card is still valid.
- AC-4. Given another user, including a household co-member, when they try to edit or delete the master record, then the server rejects it and the card is unchanged.
- AC-5. Given any card operation, when the payload is inspected, then it has no field for the full card number, CVV, or PIN, and submitted values of that kind are rejected rather than stored.

## Edge cases and exceptions

- Making the card available in a household is TASK-022, not automatic on create.

## Out of scope

- Household-owned cards (TASK-021).
- Invoice calculation (TASK-029).
- Bank network tokenization.

## Open questions

- OQ-017 allowed closing and due days.
- OQ-021 decimal scale and maximum, for the optional limit.
