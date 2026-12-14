# TASK-036 — Soft-delete, restore, and purge

Origin: spec.md §8.1; data-model.md §8 | Epic: EP-10 | Status: Ready
Dependencies: TASK-019, TASK-025


## Context and objective

Some records can be soft-deleted and restored for a recovery window. Ordinary views hide them. After the window, an automated purge removes eligible rows without breaking history that must remain. Which records those are is OQ-031.

## Functional requirements

- FR-1. Soft-delete stores `deleted`, `deleted_at`, and `deleted_by`, and removes the record from ordinary views and reports.
- FR-2. A user who may manage that resource can restore it during the window. Restore clears the pending purge.
- FR-3. Deleting again after a restore starts a new window from the new `deleted_at`.
- FR-4. The window is 15 × 24 hours from the stored UTC instant.
- FR-5. After the window, purge removes only the entities custom categories and expenses allows, and only when referential integrity and audit readability still hold.
- FR-6. Delete and restore are separate audit events (TASK-040).

## Non-functional requirements

- NFR-1. Purge is automatic. It does not depend on a person opening the screen.
- NFR-2. A row that cannot be removed without breaking a required historical or audit reference stays soft-deleted and stays out of ordinary views (OQ-031).
- NFR-3. Audit events are never purged by this task.

## Business rules

- BR-1. Soft-delete is not expense cancel (TASK-028) and is not card deletion (TASK-023) and is not household archive (TASK-016).
- BR-2. Payments and closed invoices are not rewritten to hide a soft-deleted parent if OQ-031 keeps them out of the purge set.

## Acceptance criteria

- AC-1. Given an entity that OQ-031 makes eligible and a user who may manage it, when they soft-delete it, then ordinary lists omit it and `deleted_at` is set.
- AC-2. Given that row inside the OQ-013 window, when an authorized user restores it, then it returns to ordinary views and will not be purged from the old window.
- AC-3. Given a restored row that is deleted again, when the window is evaluated, then it uses the new `deleted_at`.
- AC-4. Given a row past the window that OQ-031 says can be physically removed, when purge runs, then the row is gone and any audit event about it is still readable.
- AC-5. Given a row past the window that cannot be removed without breaking history, when purge runs, then the row remains soft-deleted, stays hidden from ordinary views, and references still resolve for audit.
- AC-6. Given a user without manage permission, when they delete or restore, then the server rejects it.
- AC-7. Given delete and a later restore, when audit is read, then there are two events.

## Edge cases and exceptions

- Purging twice is safe. A missing row does not fail the whole run.
- Account deletion and household expiry are separate tasks.

## Out of scope

- Choosing extra entities beyond custom categories and expenses.
- Receipt files. There are none in V1.

## Open questions

- OQ-013 window measurement.
- OQ-031 the entity list and the "keep the row if history needs it" rule.
