# TASK-003 — Money and calendar dates

Origin: spec.md §6.2, §9, §11; data-model.md §10; constitution.md §3 | Epic: EP-01 | Status: Ready
Dependencies: TASK-047

## Context and objective

Money and dates are product invariants. Later tasks build on them. Amounts stay exact. Date-only business values do not move when a timezone changes. Event instants are stored in UTC.

## Functional requirements

- FR-1. Monetary amounts are represented and persisted as exact decimals, never as binary floating-point values.
- FR-2. Event instants are stored in UTC.
- FR-3. Date-only values (including birth dates, due dates, and card cycle dates) are stored and returned as calendar dates, not as instants.

## Non-functional requirements

- NFR-1. A test can prove an amount that is not exactly representable in binary floating point (for example 0.10) round-trips without a one-cent drift.
- NFR-2. Changing the timezone used to display an instant does not change the stored instant or any stored date-only value.

## Business rules

- BR-1. Display of an instant uses a timezone. The default timezone for Brazilian users is `America/Sao_Paulo` (spec.md §9). V1 has no per-user timezone field. Every instant is displayed in `America/Sao_Paulo`.
- BR-2. The minimum expense of BRL 0.01, the decimal scale, and the maximum amount are OQ-021. This task does not set them. It only forbids inexact representations.

## Acceptance criteria

- AC-1. Given a monetary amount of 0.10, when it is accepted and read back, then the result is exactly 0.10.
- AC-2. Given a date-only due date of 2026-03-10, when it is stored and later read by a client in any timezone, then the calendar date is still 2026-03-10.
- AC-3. Given an event instant, when it is stored and the display timezone changes, then the stored UTC instant is unchanged.
- AC-4. Given an API field that is money, when the contract is inspected, then the field is documented as an exact decimal and not as a binary floating-point number.

## Edge cases and exceptions

- Leap days and month lengths for card cycles belong to TASK-024 and TASK-029, after OQ-017 and OQ-018.
- This task does not accept or reject a business amount below 0.01. TASK-025 will, after OQ-021.

## Out of scope

- Currency conversion. The product currency is BRL.
- Choosing column types by brand name. The Developer maps these invariants to the database without weakening them.

## Open questions

Scale and maximum are decided in the expense tasks. This task still only forbids inexact money.
