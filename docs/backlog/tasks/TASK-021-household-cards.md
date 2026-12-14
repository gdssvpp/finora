# TASK-021 — Register a household-owned card

Origin: spec.md §7.1; data-model.md §4 | Epic: EP-05 | Status: Ready
Dependencies: TASK-010, TASK-013


## Context and objective

A household can own a card that authorized members use inside that household. That card is not added to the creator's personal registry.

## Functional requirements

- FR-1. The household OWNER can create and maintain a household-owned card. A member can do it only with the approved `CARD_MANAGE` capability.
- FR-2. The card belongs to one household and is available to members who are allowed to use household cards.
- FR-3. Last 4 digits, expiration, credit days, debit rules, and the expired-card rule are the same as for a personal card (TASK-020).
- FR-4. The card does not appear in the creator's personal card registry.

## Non-functional requirements

- NFR-1. No PAN, CVV, PIN, or credential is stored or logged.
- NFR-2. A different household cannot read or change the card.

## Business rules

- BR-1. Household-owned and personal cards stay distinct records.
- BR-2. Deletion or deactivation does not erase historical obligations (TASK-023).

## Acceptance criteria

- AC-1. Given a household owner, when they create a household card, then members who can read cards in that household can see it, and it is absent from the creator's personal registry.
- AC-2. Given a user who is not a member, when they request the card, then the server rejects the request.
- AC-3. Given a credit household card, when closing or due days fall outside OQ-017, then the save is rejected.
- AC-4. Given a debit household card, when it is saved, then it has no closing day, due day, or credit limit.
- AC-5. Given a create or update, when stored data and logs are inspected, then they contain no full card number, CVV, or PIN.

## Edge cases and exceptions

- A member without `CARD_MANAGE` cannot create or edit a household card. The owner can.

## Out of scope

- Personal card availability (TASK-022).
- Sharing this card into another household. The baseline does not allow that.

## Open questions

None. Days are 1–31, clamped to the last day of the month. `CARD_MANAGE` is denied by default and grantable. The owner can always manage household cards.
