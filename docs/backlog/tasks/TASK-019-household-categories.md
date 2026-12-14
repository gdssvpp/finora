# TASK-019 — Manage household custom categories

Origin: spec.md §6.1; data-model.md §3 | Epic: EP-04 | Status: Ready
Dependencies: TASK-010, TASK-013, TASK-018


## Context and objective

A household can add its own categories, up to 20, with names that stay unique inside that household. Deleting one must not break expenses that already use it. How that is done is OQ-016.

## Functional requirements

- FR-1. The household OWNER can create, update, and delete custom categories. A MEMBER can do it only with `CATEGORY_MANAGE`, which is denied by default and grantable (TASK-013).
- FR-2. Normalized custom names are unique per household.
- FR-3. The household cannot have more than 20 custom categories. Defaults and `Sem Categoria` do not consume those slots (TASK-018).
- FR-4. Removal of a category that expenses use follows only soft-delete: hide it from new pickers, keep the historical reference, and do not physically purge it while any expense references it.

## Non-functional requirements

- NFR-1. Uniqueness and the cap are enforced on the server, including two concurrent creates that would exceed 20 or collide on the name.
- NFR-2. Create, rename, and delete of a custom category are audited (TASK-040). Reason: spec.md §8.4 requires traceability of relevant business actions, and category removal affects history. This is a reversible scope choice inside an already required audit duty, not a new business outcome.

## Business rules

- BR-1. A custom category belongs to one household and is not visible in another.
- BR-2. Uniqueness trims, collapses internal whitespace to one space, and casefolds. The stored name may keep the user's casing. A custom name that matches a default or `Sem Categoria` under that comparison is rejected.

## Acceptance criteria

- AC-1. Given a manager and fewer than 20 custom categories, when they create a name that does not collide, then the category exists only in that household.
- AC-2. Given an existing custom name, when another category is created or renamed to the same normalized name in that household, then the second write is rejected.
- AC-3. Given 20 custom categories, when a manager creates another, then it is rejected.
- AC-4. Given the same name in another household, when it is created there, then both households keep their own category.
- AC-5. Given a category referenced by an expense, when it is removed under soft-delete: hide it from new pickers, keep the historical reference, and do not physically purge it while any expense references it, then existing expenses still have a coherent category reference and ordinary new-expense pickers follow that answer.
- AC-6. Given a member without category-management capability, when they create or delete a custom category, then the server rejects it.

## Edge cases and exceptions

- Two concurrent creates of the 20th and 21st slot result in exactly one success.
- Restoring a soft-deleted category, if OQ-016 uses soft-delete, follows TASK-036's window.

## Out of scope

- Global default catalog contents (TASK-018).
- Reassignment wizards, unless OQ-016 replaces the suggestion with reassignment.

## Open questions

None. The actor is FR-1. Uniqueness is BR-2. Removal is FR-4.
