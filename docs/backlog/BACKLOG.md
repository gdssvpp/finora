# Finora backlog

Baseline: `spec.md` v2.0, `data-model.md` v1.0, `constitution.md` v1.0.  
Origin of every task: that baseline. There is no `PROP-###` document.  
Repository state when this backlog was written: Spring Boot skeleton only (`FinoraApplication`, root `pom.xml`). No product behavior is implemented. Not verified by running the application.

## Status legend

| Status | Meaning |
|---|---|
| Ready | Authorized to implement. Acceptance criteria do not depend on an open question. |
| Blocked | Not authorized. An open question or a Blocked dependency would force an invented rule. |
| In progress | Developer has started it. |
| In validation | In QA and code review. |
| Done | Meets `AGENTS.md` §9. The spec §14.3 checklist is additional product evidence, not a substitute. |

Decision: `Blocked` is used even though the role template lists only the four delivery statuses. Reason: marking an incomplete rule `Ready` would authorize implementation that invents business rules.

Only `Ready` tasks may be picked up. A feature branch and pull request follow `constitution.md` (Development Workflow). The agent does not commit or push unless the human asks.

## Decisions recorded here

- Origin points at the approved baseline sections, not a proposal id. Reason: the human supplied `spec.md`, `data-model.md`, and `constitution.md` as the work input, and no proposal file exists.
- Unspecified user-facing wording is not an acceptance criterion unless the baseline quotes it. Meaning must still match the criterion, in Brazilian Portuguese. Reason: the baseline fixes the product language and only a few exact strings.
- This backlog does not choose stack, libraries, schema, or package layout. Where a task states an API or security constraint, that constraint is already in the baseline.
- CX-001 is resolved: `AGENTS.md` §6 and `pom.xml` both say Spring Boot 4.2.0. No task may change that version.
- CX-002 is resolved: `AGENTS.md` §6 matches the root layout (`pom.xml`, `src/main/resources/db/migration`, Maven commands from the repository root).

## Standing dependencies

Not repeated on every row:

- Wave 0 (TASK-047) comes before every other Ready task.
- Any task that exposes an API depends on TASK-001.
- Any task that reads or writes money, instants, or date-only values depends on TASK-003.
- No task that inserts or updates a product row starts before TASK-040 is Done. Adding audit afterward means rewriting every feature.
- Web and Mobile must follow the same business rules. Feature screens start only after the API they call is Ready and implemented. TASK-042 is the shell only.

## Development sequence

Checked against the tree on 2026-12-13 (updated after TASK-047 implementation on `feat/TASK-047-baseline-safety-and-persistence`). Committed config uses `${FINORA_*}` placeholders in `application.yml`, Hibernate `ddl-auto` is `none`, Flyway migrations live under `src/main/resources/db/migration`, Validation/Actuator/Flyway/OpenAPI are in `pom.xml`, and `/docs` is not gitignored. TASK-047 remains open until QA and Code Review close and AGENTS.md §9 is met. A database password still exists in git history (`c196351`); do not print it. Do not rewrite history inside TASK-047. The human must rotate any credential that matches the historical value.

Do the waves in order. Tasks inside one step may run in parallel. Do not start a wave until the previous wave's gate is Done.

| Wave | Do these | Gate before the next wave |
|---|---|---|
| 0 | TASK-047 only. No product tables. | Secrets are out of committed config, Flyway owns the schema, `/docs` can be committed. |
| 1 | In parallel: TASK-001, TASK-002, TASK-003. Then TASK-040. Then TASK-018. TASK-042 may proceed in parallel as a visual shell with no feature screens. | Errors, exact money, UTC instants, and immutable audit exist. Defaults exist. |
| 2 | TASK-004. Then, in parallel, TASK-005 and TASK-009. After TASK-005, in parallel: TASK-006, TASK-007, TASK-008. Also TASK-033 (inbox only) and TASK-020 (personal cards). | A person can register, sign in, and keep a personal card. |
| 3 | TASK-010. Then, in parallel: TASK-011, TASK-013, TASK-014. Then TASK-012, TASK-015, and TASK-016. TASK-041 after TASK-013. TASK-043 after the auth APIs and TASK-042. | A household exists, with limits, permissions, invite, leave, and archive. |
| 4 | TASK-019, TASK-021, then TASK-022. | A household has categories and an eligible card. Expenses must not start before this. |
| 5 | TASK-025, then TASK-026, then TASK-028 and TASK-023. TASK-027 after TASK-025 and TASK-033. TASK-044 after the household APIs and TASK-042. | One-shot and installment expenses can be saved, edited, and canceled. Removing a card does not erase what is already owed. |
| 6 | TASK-029, then TASK-024 and TASK-030. Then, in parallel, TASK-031 and TASK-032. TASK-035 after TASK-029. | Invoices, payments, and the dashboard API read real expenses. Changing a cycle does not rewrite a closed invoice. |
| 7 | TASK-034. TASK-036. TASK-039, and only then TASK-038. TASK-037. TASK-045 after TASK-030 and TASK-042. TASK-046 after TASK-035 and TASK-042. | Import exists before expiry deletes a household. Screens follow the API they call. |

Not in this version: TASK-017. The plan enum changes only by a direct database update from the human operator.

Do not reorder these pairs. The second one breaks or has to be redone if it lands first:

- Product persistence before TASK-047 (schema would be created by Hibernate, and a secret would stay in git).
- Product writes before TASK-040 (audit would be bolted on later).
- Expenses before categories and card availability (TASK-019, TASK-022).
- Invoices before installment purchases (TASK-026).
- Payments before invoices (TASK-029).
- Dashboard before expenses and invoices (TASK-025, TASK-029).
- Household expiry (TASK-038) before import (TASK-039).
- A feature screen before its API.

## Global out of scope (V1)

Do not specify or treat as present: Open Finance or bank integrations; payments initiated by Finora; automatic statement import; tax accounting; AI classification; email or push delivery; investment management; generic CSV/Excel import or export; receipt upload or storage; offline writes; SaaS billing charges; Google login; income, goals, and generic report modules. Dashboard and archive summaries must not invent income (OQ-030).

## Modules and epics

| Module | Epic | Tasks |
|---|---|---|
| M-PLATFORM Platform contracts | EP-01 | TASK-001–003, TASK-047 |
| M-IDENTITY Identity and sessions | EP-02 | TASK-004–009 |
| M-HOUSEHOLD Households and access | EP-03 | TASK-010–017 |
| M-CATEGORY Categories | EP-04 | TASK-018–019 |
| M-CARD Cards | EP-05 | TASK-020–024 |
| M-EXPENSE Expenses | EP-06 | TASK-025–028 |
| M-PAYMENT Invoices and payments | EP-07 | TASK-029–032 |
| M-NOTIFICATION Notifications | EP-08 | TASK-033–034 |
| M-DASHBOARD Dashboard | EP-09 | TASK-035 |
| M-RETENTION Retention and import | EP-10 | TASK-036–039 |
| M-AUDIT Audit | EP-11 | TASK-040–041 |
| M-EXPERIENCE Web and Mobile | EP-12 | TASK-042–046 |

## Task index

| Task | Epic | Status | Depends on | Blocked by |
|---|---|---|---|---|
| [TASK-047](tasks/TASK-047-baseline-safety-and-persistence.md) Baseline safety and persistence | EP-01 | Ready | — | — |
| [TASK-001](tasks/TASK-001-standardized-api-errors.md) Standardized API errors | EP-01 | Ready | TASK-047 | — |
| [TASK-002](tasks/TASK-002-operational-health-signal.md) Operational health signal | EP-01 | Ready | TASK-047 | — |
| [TASK-003](tasks/TASK-003-money-and-calendar-dates.md) Money and calendar dates | EP-01 | Ready | TASK-047 | — |
| [TASK-004](tasks/TASK-004-register-account.md) Register account | EP-02 | Ready | TASK-001, TASK-003 | — |
| [TASK-005](tasks/TASK-005-login-session.md) Login session | EP-02 | Ready | TASK-004 | — |
| [TASK-006](tasks/TASK-006-refresh-and-reuse-detection.md) Refresh and reuse detection | EP-02 | Ready | TASK-005 | — |
| [TASK-007](tasks/TASK-007-revoke-sessions.md) Revoke sessions | EP-02 | Ready | TASK-005 | — |
| [TASK-008](tasks/TASK-008-change-password.md) Change password | EP-02 | Ready | TASK-005 | — |
| [TASK-009](tasks/TASK-009-current-user-profile.md) Current-user profile | EP-02 | Ready | TASK-004 | — |
| [TASK-010](tasks/TASK-010-household-create-and-view.md) Create and view households | EP-03 | Ready | TASK-004 | — |
| [TASK-011](tasks/TASK-011-plan-limits.md) Plan limits | EP-03 | Ready | TASK-010 | — |
| [TASK-012](tasks/TASK-012-household-invitations.md) Household invitations | EP-03 | Ready | TASK-010, TASK-011 | — |
| [TASK-013](tasks/TASK-013-member-permissions.md) Member permissions | EP-03 | Ready | TASK-010 | — |
| [TASK-014](tasks/TASK-014-transfer-ownership.md) Transfer ownership | EP-03 | Ready | TASK-010 | — |
| [TASK-015](tasks/TASK-015-leave-household.md) Leave household | EP-03 | Ready | TASK-010, TASK-014 | — |
| [TASK-016](tasks/TASK-016-archive-and-reactivate-household.md) Archive and reactivate | EP-03 | Ready | TASK-010, TASK-011 | — |
| [TASK-017](tasks/TASK-017-plan-downgrade.md) Plan downgrade | EP-03 | Blocked | TASK-011, TASK-014, TASK-016 | deferred; no in-app plan change |
| [TASK-018](tasks/TASK-018-default-categories.md) Default categories | EP-04 | Ready | TASK-001, TASK-047 | — |
| [TASK-019](tasks/TASK-019-household-categories.md) Household categories | EP-04 | Ready | TASK-010, TASK-013, TASK-018 | — |
| [TASK-020](tasks/TASK-020-personal-cards.md) Personal cards | EP-05 | Ready | TASK-004 | — |
| [TASK-021](tasks/TASK-021-household-cards.md) Household cards | EP-05 | Ready | TASK-010, TASK-013 | — |
| [TASK-022](tasks/TASK-022-personal-card-availability.md) Personal-card availability | EP-05 | Ready | TASK-010, TASK-020 | — |
| [TASK-023](tasks/TASK-023-card-removal-preserves-obligations.md) Card removal preserves obligations | EP-05 | Ready | TASK-020, TASK-021, TASK-026 | — |
| [TASK-024](tasks/TASK-024-change-card-cycle.md) Change card cycle | EP-05 | Ready | TASK-020, TASK-029 | — |
| [TASK-025](tasks/TASK-025-record-expense.md) Record expense | EP-06 | Ready | TASK-010, TASK-013, TASK-018, TASK-022 | — |
| [TASK-026](tasks/TASK-026-installment-purchase.md) Installment purchase | EP-06 | Ready | TASK-025 | — |
| [TASK-027](tasks/TASK-027-duplicate-expense-warning.md) Duplicate warning | EP-06 | Ready | TASK-025, TASK-033 | — |
| [TASK-028](tasks/TASK-028-edit-or-cancel-expense.md) Edit or cancel expense | EP-06 | Ready | TASK-025, TASK-026 | — |
| [TASK-029](tasks/TASK-029-credit-card-invoices.md) Credit-card invoices | EP-07 | Ready | TASK-021, TASK-022, TASK-026 | — |
| [TASK-030](tasks/TASK-030-invoice-payments.md) Invoice payments | EP-07 | Ready | TASK-029 | — |
| [TASK-031](tasks/TASK-031-anticipate-installments.md) Anticipate installments | EP-07 | Ready | TASK-026, TASK-030 | — |
| [TASK-032](tasks/TASK-032-refinancing-agreement.md) Refinancing agreement | EP-07 | Ready | TASK-030 | — |
| [TASK-033](tasks/TASK-033-notification-inbox.md) Notification inbox | EP-08 | Ready | TASK-004 | — |
| [TASK-034](tasks/TASK-034-product-notifications.md) Product notifications | EP-08 | Ready | TASK-033 | — |
| [TASK-035](tasks/TASK-035-household-dashboard.md) Household dashboard | EP-09 | Ready | TASK-025, TASK-029 | — |
| [TASK-036](tasks/TASK-036-soft-delete-and-purge.md) Soft-delete and purge | EP-10 | Ready | TASK-019, TASK-025 | — |
| [TASK-037](tasks/TASK-037-account-deletion.md) Account deletion | EP-10 | Ready | TASK-004, TASK-014, TASK-016 | — |
| [TASK-038](tasks/TASK-038-archived-household-expiry.md) Archived household expiry | EP-10 | Ready | TASK-016 | — |
| [TASK-039](tasks/TASK-039-import-archived-expenses.md) Import archived expenses | EP-10 | Ready | TASK-016, TASK-025 | — |
| [TASK-040](tasks/TASK-040-immutable-audit-events.md) Immutable audit events | EP-11 | Ready | TASK-047, TASK-001 | — |
| [TASK-041](tasks/TASK-041-read-audit-trail.md) Read audit trail | EP-11 | Ready | TASK-010, TASK-013, TASK-040 | — |
| [TASK-042](tasks/TASK-042-visual-system-and-shell.md) Visual system and shell | EP-12 | Ready | TASK-047 | — |
| [TASK-043](tasks/TASK-043-auth-experience.md) Auth experience | EP-12 | Ready | TASK-005, TASK-007, TASK-008, TASK-009, TASK-042 | — |
| [TASK-044](tasks/TASK-044-household-experience.md) Household experience | EP-12 | Ready | TASK-012, TASK-014, TASK-016, TASK-042 | — |
| [TASK-045](tasks/TASK-045-money-management-experience.md) Money-management experience | EP-12 | Ready | TASK-025, TASK-026, TASK-030, TASK-042 | — |
| [TASK-046](tasks/TASK-046-dashboard-experience.md) Dashboard experience | EP-12 | Ready | TASK-035, TASK-042 | — |

## Traceability

| Baseline | Tasks |
|---|---|
| spec §3.4, §12 errors, health, logs | TASK-001, TASK-002 |
| spec §9, §6.2 money and dates; constitution exact decimals | TASK-003 |
| spec §4, data-model §1 | TASK-004–009, TASK-043 |
| spec §5, data-model §2 | TASK-010–017, TASK-044 |
| spec §6.1, data-model §3 | TASK-018, TASK-019 |
| spec §7.1–7.3, data-model §4 | TASK-020–024 |
| spec §6.2–6.3, §7.4, data-model §5–6 | TASK-025–032, TASK-045 |
| spec §10, data-model §7 | TASK-033, TASK-034 |
| spec §3.4 dashboard, §13 | TASK-035, TASK-042, TASK-046 |
| spec §8, data-model §8–9 | TASK-036–039 |
| spec §5.3, §8.4, §12 | TASK-040, TASK-041 |
| constitution §§2–5 | Constraints inside the tasks above, not a separate task |

Questions and conflicts: `OPEN_QUESTIONS.md`.
