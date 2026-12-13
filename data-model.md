# Finora — Domain Data Model

**Version:** 1.0  
**Status:** Logical model aligned with approved product decisions  
**Currency:** BRL  
**Timezone handling:** Instants in UTC; date-only business values remain local calendar dates

This document describes domain concepts, their relationships, and data invariants. It is a logical model, not a final SQL schema. Exact columns, indexes, enum representations, and migration details are chosen during implementation without violating these invariants.

## 1. Identity and sessions

### User
Represents an authenticated person.

Core attributes:
- `id`
- `name`
- `email` (unique after normalization)
- `birth_date` (date-only)
- `password_hash`
- `created_at`
- `updated_at`
- `account_status` / deletion state as required by the account lifecycle

Never store a plaintext password. Never expose `password_hash` through API responses.

### UserSession
Represents one independent authenticated device/session.

Core attributes:
- `id`
- `user_id`
- `refresh_token_hash`
- `created_at`
- `last_activity_at`
- `absolute_expires_at`
- `revoked_at`
- `replaced_by_session_token_id` or equivalent rotation lineage metadata
- client/device metadata only where justified

A user may have multiple active sessions. Raw refresh tokens are never persisted.

Relationship: User 1 — N UserSession.

## 2. Households and membership

### Household
A shared financial space.

Core attributes:
- `id`
- `name`
- `status` (`ACTIVE`, `ARCHIVED`, and lifecycle states if needed)
- `created_by`
- `created_at`
- `updated_at`
- `archived_at`
- archive-expiry metadata

Household financial data is scoped to a household.

### HouseholdMembership
Associates a user with a household.

Core attributes:
- `id`
- `household_id`
- `user_id`
- `role` (`OWNER`, `MEMBER`)
- `joined_at`
- membership status/left timestamp where historical attribution requires it

Invariant: unique `(household_id, user_id)`. A user may belong to multiple households subject to plan limits. A household must always have an administrator while active.

Relationship: Household N — M User through HouseholdMembership.

### MemberPermission
Stores per-member capability overrides/grants within a household.

Core attributes:
- `id`
- `membership_id`
- `capability`
- `granted` or equivalent explicit permission state
- `updated_by`
- `updated_at`

Permissions are household-scoped. OWNER administrative capabilities cannot be removed from the OWNER.

### HouseholdInvitation
Represents a time-limited invitation code.

Core attributes:
- `id`
- `household_id`
- `code_hash`
- `created_by`
- `created_at`
- `expires_at`
- `cancelled_at`
- status

Codes are reusable until expiry/cancellation/capacity exhaustion. They do not reserve household slots. Redemption must be concurrency-safe.

### Plan / Subscription Entitlement
Represents the current plan limits available to a user.

Logical limits:
- Free: max 1 owned + 1 joined household.
- Medium: max 3 owned + 2 joined.
- Premium: max 5 owned + 5 joined.

Whether entitlement is stored as subscription records or configuration is an implementation choice; do not duplicate limit values inconsistently across clients.

## 3. Categories

### DefaultCategory
A globally available system category.

Core attributes:
- `id`
- `name`
- optional display metadata
- active/versioning state if needed

### HouseholdCategory
A household-specific custom category.

Core attributes:
- `id`
- `household_id`
- `name`
- optional `color` / display metadata
- `created_at`
- `updated_at`
- soft-delete fields where applicable

Invariant: normalized category name unique within household; no more than 20 custom categories per household. Expenses may also reference a default category according to the chosen mapping strategy.

## 4. Cards and availability

The model must distinguish card ownership, household availability, and historical use. Do not collapse these into one household-bound card table without preserving the ownership distinction.

### PersonalCard
A card registered in a user's personal registry.

Core attributes:
- `id`
- `owner_user_id`
- `name`
- `type` (`CREDIT`, `DEBIT`)
- `credit_limit` (credit only; optional)
- `closing_day` (credit only)
- `due_day` (credit only)
- `expiration_date` if required
- `status` (`ACTIVE`, `INACTIVE`, `DELETED` or lifecycle equivalent)
- `created_at`
- `updated_at`

Do not store full card number, CVV, PIN, or authentication credentials.

### HouseholdCard
A card owned by one household and available to its authorized members.

Core attributes:
- `id`
- `household_id`
- `name`
- `type`
- credit-card cycle/limit configuration where applicable
- lifecycle status and timestamps

### PersonalCardAvailability
Associates a personal card with a household in which it may be used.

Core attributes:
- `id`
- `personal_card_id`
- `household_id`
- `available_from`
- `unavailable_at`
- status

Invariant: availability is an association, not a duplicate PersonalCard. Removing availability prevents new use but does not delete historical references.

## 5. Expenses and installments

### Expense
Represents one financial purchase/expense.

Core attributes:
- `id`
- `household_id`
- `type` (`FIXED`, `VARIABLE`) if retained in product behavior
- `description`
- `total_amount` (exact decimal; minimum BRL 0.01)
- `payment_method`
- `due_date` where applicable
- `status`
- category reference (default or household category)
- card reference, nullable for non-card methods
- creator and last-editor attribution
- `created_at`
- `updated_at`
- soft-delete metadata where applicable
- import/source metadata where required

A card reference must preserve the card identity/type used at purchase time even if the card later becomes unavailable or deleted. Historical records must not depend on a live card being selectable.

### Installment
Represents one scheduled portion of an installment purchase.

Core attributes:
- `id`
- `expense_id`
- `installment_number`
- `amount`
- `due_date`
- `status`
- paid/anticipated state and relevant timestamps
- invoice-cycle reference where applicable
- `created_at`
- `updated_at`

Relationships:
- Household 1 — N Expense.
- Expense 1 — N Installment.
- Expense total equals the exact sum of its installments when installment structure applies.
- Each installment belongs to exactly one expense.
- Installment number is unique within its expense.
- One installment's payment state is independent of other installments.

## 6. Credit-card invoices and payments

### CardInvoice
Represents a billing cycle for a credit card.

Core attributes:
- `id`
- card reference (personal or household card identity)
- `household_id` for household financial context
- `cycle_start_date`
- `closing_date`
- `due_date`
- `total_amount`
- `status` (`OPEN`, `CLOSED`, `PARTIALLY_PAID`, `PAID`, as domain semantics require)
- configuration snapshot/version used to calculate the cycle
- timestamps

Closed invoices are immutable with respect to later card configuration changes.

### InvoiceInstallmentAllocation
Associates an installment with the invoice cycle to which it belongs.

Core attributes:
- `id`
- `installment_id`
- `invoice_id`
- allocated amount

An installment allocation must be traceable and must not be silently moved after invoice closure.

### Payment
Represents a payment event against an installment or invoice.

Core attributes:
- `id`
- `household_id`
- target reference (`installment_id` and/or `invoice_id`, with explicit domain constraints)
- `amount`
- `paid_at` (instant)
- `created_by`
- `created_at`
- payment method/reference metadata where applicable
- idempotency key or request identity where required

Partial invoice payments are supported. Keep invoice total, cumulative paid amount, and remaining balance distinguishable. Payment history is append-oriented; do not overwrite earlier payment events.

### RefinancingAgreement
Represents a manually agreed refinancing/renegotiation.

Core attributes:
- `id`
- original invoice/debt reference
- original balance snapshot
- agreed amount
- paid amount
- remaining amount
- agreement/payment history
- created/updated timestamps and actor attribution

No automatic interest calculation or automatic balance rollover is implied. Refinanced amounts are not new card purchases.

## 7. Notifications

### Notification
An in-app notification.

Core attributes:
- `id`
- `recipient_user_id`
- `household_id` when relevant
- `category` (`FINANCIAL`, `COLLABORATION`, `SECURITY`, `SYSTEM`)
- `title` / safe message payload
- `created_at`
- `read_at`
- related subject reference/snapshot

V1 has no email or push-delivery entity/flow.

## 8. Audit and retention

### AuditEvent
An immutable business audit event.

Core attributes:
- `id`
- `actor_identity_snapshot` sufficient to identify who acted under the approved privacy/retention policy
- `household_identity_snapshot` where relevant
- `action`
- `subject_type`
- `subject_identity_snapshot` sufficient to identify what the action concerned even after source purge
- `occurred_at` (UTC instant)
- relevant before/after or event-detail snapshot, limited to what is necessary and permitted
- correlation/request identifier where available

Audit events must remain readable after the related business record is purged. Do not rely exclusively on foreign keys to purgeable rows. No application operation may edit/delete audit events.

**Privacy constraint:** the product requires exact traceability of actor, action, and subject. The precise retained identifiers/details and legal basis must be explicitly reconciled with data minimization, account deletion, and applicable law before public launch. Do not label identifiable audit data anonymous.

### Soft-delete metadata
For applicable entities:
- `deleted`
- `deleted_at`
- `deleted_by`

Eligible soft-deleted records are purged after 15 days unless restored. Restoration cancels purge; a new deletion restarts the period.

### HouseholdArchiveSummary
An anonymized aggregate retained after the household's 15-day archive period.

Potential aggregate fields:
- total income/expenses/balance
- category aggregates
- monthly trends
- paid/pending aggregates
- other non-identifying totals

Do not retain actor names, user IDs, or other identifiers in a summary described as anonymized. Exact retained fields require privacy/legal review.

## 9. Import mapping concepts

Import is limited to archived-household-to-active-household expense import during the 15-day archive recovery window.

The import operation must preserve:
- description, amount, purchase date
- installment structure and relevant payment history
- source provenance and audit trail

Destination mapping:
- unmatched category → `Sem Categoria`
- unavailable source card in destination → `Cartão Inválido`
- invoice/payment dates recalculated according to destination card rules where applicable

Copy vs move is selected by the user. The transaction semantics, treatment of paid/future installments, and exact audit events must be defined in the import use case before implementation.

## 10. Cross-cutting invariants

1. All household-owned financial records are scoped to a household and access-checked on every backend operation.
2. A user may participate in multiple households within plan limits.
3. Money uses exact decimal arithmetic.
4. Date-only business concepts are not converted as UTC instants.
5. Event timestamps are stored as UTC instants.
6. Parent expense and installments are created atomically.
7. Payments and invoice balance changes are transactionally consistent.
8. Closed invoices and historical payments are not silently rewritten.
9. Card deletion/unavailability never erases historical financial obligations.
10. Audit events are immutable and remain interpretable after source-record purge.
11. Invitation redemption enforces unique membership and capacity under concurrency.
12. Soft deletion/purge must preserve referential integrity and required audit traceability.

## 11. Implementation notes

This is a logical model, not a mandate to create every listed table in the first development iteration. The PO/plan process determines module sequencing. During implementation, the developer must propose concrete relational mappings, indexes, uniqueness constraints, and migration strategy that satisfy these invariants. Any change to a domain invariant requires explicit approval and an update to this document and `spec.md`.
