# TASK-027 — Warn about a duplicate expense

Origin: spec.md §6.3 | Epic: EP-06 | Status: Ready
Dependencies: TASK-025, TASK-033


## Context and objective

If another expense in the same household already has the same normalized description, amount, due date, and category, the creator is warned and may continue or cancel. The warning never blocks a confirmed save. Other members do not approve or reject it.

## Functional requirements

- FR-1. Comparison uses the same household, normalized description (OQ-024), exact amount, exact due date, and the same category.
- FR-2. The creator receives a warning with a way to continue and a way to cancel before the expense is committed.
- FR-3. Continuing saves the expense. Canceling saves nothing.
- FR-4. Other members are not given an approve or reject action.
- FR-5. Other members are not notified. They are not asked to approve or reject the expense.

## Non-functional requirements

- NFR-1. There is no unique database constraint on description, amount, due date, and category.
- NFR-2. This warning is not payment idempotency (TASK-030).

## Business rules

- BR-1. A duplicate candidate in another household is ignored.
- BR-2. Which rows count as candidates is only not canceled and not soft-deleted.
- BR-3. The save that continues still obeys every TASK-025 rule.

## Acceptance criteria

- AC-1. Given an active expense and a second submission with the same normalized description, amount, due date, and category in that household, when the creator submits without continuing, then nothing new is stored and they are shown a warning with continue and cancel.
- AC-2. Given that warning, when they continue, then the new expense is stored even though the candidate exists.
- AC-3. Given that warning, when they cancel, then the new expense is not stored and the original is unchanged.
- AC-4. Given a similar expense in another household, when they submit, then no duplicate warning is raised for that reason.
- AC-5. Given any other member, when the expense is saved, then they have no control that approves or rejects it.
- AC-6. Given two identical confirmed expenses, when both are stored, then the product still accepts both. No uniqueness constraint prevents AC-2.

## Edge cases and exceptions

- Matching is not fuzzy beyond the approved normalization. A different category is not a duplicate.

## Out of scope

- Merging the two expenses.
- Blocking the save because of the match.

## Open questions

- OQ-024 how the description is normalized.
- OQ-024a which existing expenses count as candidates.
- OQ-025 whether other members must be notified.
