# TASK-035 — Household financial summary

Origin: spec.md §2.1, §3.4, §13.3 | Epic: EP-09 | Status: Ready
Dependencies: TASK-025, TASK-029


## Context and objective

Members can see a consolidated picture of one household. There is no income figure. For a selected calendar month in `America/Sao_Paulo`, show expense totals due in that month, the amount still pending, the amount paid in that month, the breakdown by category, upcoming unpaid items inside the 3-day lead, and open or partially paid invoice totals when invoices exist. The trend is that month plus the previous five. An empty month is zero.

## Functional requirements

- FR-1. The summary is scoped to one household the caller is allowed to read.
- FR-2. The figures are exactly those in the approved expense-only dashboard. No income figure is shown unless that answer explicitly adds income, which the current suggestion does not.
- FR-3. Amounts are exact decimals. Date buckets use calendar dates in the viewer's timezone and do not shift stored instants (TASK-003, spec.md §9).
- FR-4. Another household's data is never included, even if the same user is a member of both. The caller selects the household on the request; the server checks it.

## Non-functional requirements

- NFR-1. Authorization is server-side.
- NFR-2. The response is not a place to return fake demo numbers.
- NFR-3. A household the caller cannot access, including one past archive expiry (TASK-038), is rejected.

## Business rules

- BR-1. Dashboard totals are derived from stored expenses, payments, and invoices. They are not a second ledger that can drift.
- BR-2. Color meaning in the client is TASK-042 and TASK-046. This task defines the numbers.

## Acceptance criteria

- AC-1. Given household data and the approved expense-only dashboard, when an allowed member requests the summary for a month, then every figure in that answer matches the stored records and no extra income figure appears.
- AC-2. Given the same user and a second household, when they request household A, then household B's amounts are absent.
- AC-3. Given a non-member, when they request the summary, then the server rejects it.
- AC-4. Given an expense of 0.10, when it falls in the requested bucket, then the total includes exactly 0.10.
- AC-5. Given an empty month, when they request it, then the answer shows zero for that bucket rather than an error.

## Edge cases and exceptions

- Archived-but-still-in-window households may be viewed read-only (TASK-016). The summary may be read. It must not offer a mutation.
- Soft-deleted expenses are excluded from ordinary totals (spec.md §8.1) once TASK-036 exists.

## Out of scope

- Income, goals, and a general report builder.
- Charts styling (TASK-046).
- Export to CSV or Excel.

## Open questions

- OQ-030 which measures exist, the month window, and the income contradiction.
