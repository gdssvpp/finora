# TASK-038 — Expire an archived household

Origin: spec.md §8.3; data-model.md §8 | Epic: EP-10 | Status: Ready
Dependencies: TASK-016


## Context and objective

When the archive recovery window ends, the household disappears from the product. Direct links and direct API calls fail. Eligible original data is physically deleted. An anonymized aggregate may remain. The exact aggregate is OQ-032 and still needs legal review before a public launch.

## Functional requirements

- FR-1. At the end of the OQ-013 window, members can no longer view, recover, reactivate, or import from that household.
- FR-2. Denial is enforced on the server for direct identifiers, not only by hiding a menu.
- FR-3. Eligible original household data is physically deleted. Audit events that must survive are not deleted (TASK-040).
- FR-4. The retained summary contains only what expense total, amount paid, amount pending, and monthly expense totals, plus global-default category totals only allows, with no names and no user or other personal identifiers.
- FR-5. The product does not describe that summary as anonymous if any identifier remains.

## Non-functional requirements

- NFR-1. Expiry runs without someone opening the household.
- NFR-2. A summary write and the denial of access are consistent: once expiry has run, no operation returns the original rows.

## Business rules

- BR-1. During the window, TASK-016 still allows view and reactivation. This task starts only when the window has ended.
- BR-2. Income is not part of the summary unless OQ-030 or OQ-032 explicitly adds it. The data model lists income as a potential field only.
- BR-3. Public launch remains blocked by OQ-034 even after this task is implemented.

## Acceptance criteria

- AC-1. Given a household whose archive window has ended, when a former member opens it by identifier or URL, then the server denies access and returns no expense, member, or card detail.
- AC-2. Given that household, when they try to reactivate or import, then both fail.
- AC-3. Given expiry has run, when original household rows eligible for deletion are requested, then they are gone.
- AC-4. Given expense total, amount paid, amount pending, and monthly expense totals, plus global-default category totals only, when the retained summary is read by whatever operational path that answer allows, then it contains only those aggregates and no name, user id, or other personal identifier.
- AC-5. Given an audit event about the household, when it is read under TASK-041, then it is still readable after the original household row is gone, or the task stops if that cannot be done without keeping identifiers the summary was forbidden to keep. Do not "fix" that by deleting the audit event.

## Edge cases and exceptions

- Expiry of an already expired household does nothing further.
- A household still inside the window is untouched by this task.

## Out of scope

- The legal sign-off itself (OQ-034). Implementation can store the accepted aggregates and must not launch publicly on that alone.
- Member-facing analytics beyond the summary.

## Open questions

- OQ-013 when the window ends.
- OQ-032 which aggregates remain, and the ban on identifiers.
- OQ-030 if the summary is tempted to show income. Do not add income from this task.
