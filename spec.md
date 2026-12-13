# Finora — Product & Technical Specification

**Product:** Finora — Personal and Family Finance Management  
**Version:** 2.0  
**Status:** Consolidated baseline incorporating approved product decisions  
**Language:** English for engineering documentation; user-facing product language: Brazilian Portuguese  
**Currency:** BRL  
**Default timezone:** `America/Sao_Paulo`  
**Platforms:** Web and Mobile  
**Backend delivery:** Java, Spring Boot, MySQL  
**Frontend delivery:** Angular, Ionic, Capacitor

## 1. Purpose and authority

This document defines what Finora must do and the agreed technical approach for delivering it. It is the consolidated source of truth for product behavior, business rules, system architecture, API behavior, security, frontend experience, and quality requirements.

`data-model.md` is the detailed source of truth for domain entities, attributes, relationships, cardinalities, and data invariants. `constitution.md` defines enduring project and engineering principles. `AGENTS.md` defines agent roles and working procedures. The implementation plan is maintained separately with the PO agent; this document does not prescribe a task-by-task delivery plan.

When a decision in this specification conflicts with older drafts or obsolete notes, this consolidated specification takes precedence. Do not reintroduce deferred or superseded behavior.

## 2. Product overview

Finora is a personal and family finance application. It allows people to organize expenses, installments, payments, categories, cards, financial households (hereafter **households**), and shared financial activity. Web and Mobile clients use the same backend API and enforce the same business rules.

### 2.1 Product goals

- Record and track expenses and their due dates.
- Manage installment purchases and credit-card invoices.
- Track full and partial payments.
- Organize financial activity by household and category.
- Share household financial data with authorized members.
- Support personal cards and household-owned cards.
- Maintain a durable, useful audit trail.
- Provide consolidated information for dashboards and future reporting.
- Establish a secure, modular foundation that can evolve into a SaaS product.

### 2.2 Initial scope and explicit exclusions

Version 1 focuses on manual financial management. The following are out of scope unless separately specified and approved:

- Open Finance or bank integrations.
- Payments initiated directly by Finora.
- Automatic bank-statement imports.
- Tax accounting.
- AI-based financial classification.
- Email and push notifications.
- Investment management.
- Generic CSV/Excel import and export.
- Receipt/document upload and storage.
- Offline financial write operations.
- SaaS subscription billing implementation.

**Receipts:** file upload/storage is deferred and is not part of V1. Do not implement receipt endpoints, storage entities, or upload flows as active V1 functionality.

**Notifications:** V1 supports in-app notifications only. Email and push delivery are deferred.

## 3. Technology and architecture

### 3.1 Backend stack

| Technology | Responsibility |
|---|---|
| Java | Main language |
| Spring Boot / Spring Web | Application framework and REST API |
| Spring Data JPA / Hibernate | Persistence |
| MySQL | Relational database |
| Spring Security | Authentication and authorization |
| Bean Validation | Input validation |
| Swagger / OpenAPI | API contract documentation |
| JUnit 5 / Mockito | Automated tests |
| Flyway | Database schema migrations |
| Maven | Build and dependency management |

Use stable, mutually compatible versions when the project is initialized. Record actual versions in build files and project documentation.

### 3.2 Frontend stack

| Technology | Responsibility |
|---|---|
| Angular / TypeScript | Shared application foundation |
| Ionic | Mobile-oriented UI components and patterns |
| Capacitor | Android/iOS packaging and native capabilities |
| SCSS | Styling |
| Angular Router | Navigation |
| Reactive Forms | Forms and validation |
| HttpClient / RxJS | API communication and asynchronous flows |

Web and Mobile share domain-facing models, API services, authentication/session logic, design tokens, and reusable components where appropriate. Platform-specific composition is allowed; do not maintain two unrelated application implementations.

### 3.3 Backend architecture

Use a modular monolith organized by business domain. Keep presentation, application, domain, and infrastructure responsibilities distinct.

- **Controller:** HTTP boundary, request/response mapping and input shape validation.
- **Application service/use case:** orchestration and transaction boundaries.
- **Domain:** business rules and invariants.
- **Repository:** persistence abstraction.
- **Infrastructure:** framework configuration and technical integrations.
- **DTO:** API input/output contracts.
- **Mapper:** explicit conversion between domain/persistence objects and DTOs.

Avoid business rules in controllers, direct repository access from controllers, exposing JPA entities through APIs, duplicated rules, circular module dependencies, and abstractions without a concrete need.

Suggested domain boundaries: `identity`, `household`, `category`, `card`, `expense`, `payment`, `notification`, `dashboard`, and genuinely cross-cutting `shared` components.

### 3.4 API conventions

- Base path: `/api/v1`.
- Use plural resource names and JSON by default.
- Use appropriate HTTP status codes.
- Paginate large collections and document supported filters.
- Use explicit request/response DTOs.
- Standardize error responses with a stable error code, safe message, field-level validation details where applicable, and a correlation identifier when available.
- Never return stack traces, SQL, internal paths, or infrastructure details.
- Keep OpenAPI synchronized with implemented behavior.

The resource map below is indicative, not authorization to implement all endpoints in one module. Every endpoint must document authentication, authorization, parameters, DTOs, possible errors, side effects, and tests.

Resource groups include:
- Identity: registration, login, refresh, logout, current-user profile.
- Households: creation, listing, details, membership, invitations, permissions, archive/reactivation, import.
- Categories: household category CRUD and default categories.
- Cards: personal card registry, household-owned cards, household availability associations.
- Expenses: CRUD, installment details, duplicate warning.
- Payments: installment and invoice payments, partial payments, payment history.
- Notifications: in-app notification listing and read state.
- Dashboard: household summary, trends, category breakdown, upcoming expenses and invoice information.

Do not expose a route until its behavior and authorization are specified and implemented.

## 4. Identity, authentication, and sessions

The approved authentication design is:

- Email/password authentication for V1. Google authentication may be added later.
- Short-lived JWT access tokens with a 15-minute lifetime.
- Opaque, cryptographically random refresh tokens.
- Store refresh tokens server-side only as hashes; never store raw refresh tokens.
- Rotate the refresh token on every successful refresh and invalidate the previous token.
- Detect reuse of a consumed/invalidated refresh token and apply the defined security response, including revoking the affected session/token family as appropriate.
- Multiple independent sessions/devices are allowed. A new login must not disconnect existing sessions.
- A session expires after 7 days of inactivity or 30 days absolute lifetime, whichever occurs first.
- Refresh automatically while the user is active, subject to the expiry rules.
- Logout revokes the current session. The system must support revoking individual sessions and all sessions.
- Password change revokes all active sessions.

Client storage:
- **Web:** refresh token in an `HttpOnly`, `Secure`, appropriately configured `SameSite` cookie, with CSRF defenses. Keep access tokens in memory where practical.
- **Mobile:** use platform secure storage for refresh/session credentials.
- Never store passwords or expose tokens in logs, URLs, analytics, or error messages.

Security requirements include HTTPS/TLS in deployed environments, strong password hashing (Argon2id or equivalent), secret management outside source control, JWT signature/algorithm/issuer/audience/expiry validation, login rate limiting, XSS/CSRF defenses, and backend authorization on every protected operation.

## 5. Households, plans, membership, and invitations

### 5.1 Household membership

A user may own and/or join multiple households, subject to role-specific plan limits. Household financial data belongs to the household, not to the device, session, or individual who entered a record.

Roles:
- `OWNER`: household administrator.
- `MEMBER`: household participant with permissions granted by the household owner.

### 5.2 Plan limits

| Plan | Maximum owned households | Maximum joined households | Maximum total |
|---|---:|---:|---:|
| Free | 1 | 1 | 2 |
| Medium | 3 | 2 | 5 |
| Premium | 5 | 5 | 10 |

On downgrade, the user must choose which households to retain and regularize the number of owned/joined households to the new plan limits. Shared households must have ownership transferred before the former owner leaves. A household with no other member/owner may be archived. Downgrade must not silently delete household financial data.

Archived households do not count toward plan limits. They are read-only and may be reactivated during the 15-day recovery window if the user's current plan has capacity. Billing/account/downgrade and recovery flows must remain accessible even when the user exceeds the new limits; ordinary operations requiring available capacity remain restricted until regularized.

### 5.3 Permissions

All authorization is enforced by the backend, per household and per operation. A membership record alone does not imply permission.

- All authorized members have default CRUD access to standard financial resources.
- The OWNER can customize individual MEMBER capabilities within that household.
- Capabilities may include `AUDIT_VIEW`, `MEMBER_MANAGE`, `CATEGORY_MANAGE`, `CARD_MANAGE`, and resource-specific create/read/update/delete capabilities.
- The OWNER's mandatory administrative capabilities cannot be removed from themselves: member management, permission management, ownership transfer, and household settings.
- A household must never be left without an administrator.
- Audit visibility is enabled for OWNER by default. OWNER may grant audit visibility to an individual MEMBER.
- No user, including OWNER, may edit or delete audit events through the application.
- Permission changes and ownership transfers must be audited.
- Ownership transfer is atomic: the new OWNER assumes administrative responsibilities; the former OWNER becomes MEMBER and loses OWNER-only rights. The new OWNER may subsequently grant capabilities.

Personal-card ownership rules are more restrictive than generic household card permissions; see Section 7.

### 5.4 Invitations

- Only an OWNER may generate, cancel, or reissue a household invitation code.
- Generate a cryptographically random, unpredictable code (example format: `ak4-13b5-c192`).
- A code is tied to exactly one household and allows joining as `MEMBER`.
- A code is valid for 15 minutes and is stored as a hash.
- The code may be redeemed by multiple people until expiry, cancellation, or the household becomes full. It is not single-use.
- No slot is reserved when a code is generated; capacity is consumed only when membership is successfully created.
- The joining user must be authenticated.
- Validate that the user is not already a member. Do not reveal household/member details before successful code validation.
- Rate-limit redemption attempts and audit generation, cancellation, and redemption.
- Codes become invalid if the household is archived or no longer accepts members.
- Protect concurrent redemption with a transaction and pessimistic lock on the household row. Enforce unique `(household_id, user_id)`. If one slot remains and two users redeem concurrently, exactly one succeeds; the other receives the full-household response.
- Exact full-household message: **“Esse núcleo está cheio.”**

## 6. Categories and expenses

### 6.1 Categories

Support global default categories and household-custom categories. Custom category names must be unique within a household after normalization. Maximum: 20 custom categories per household. A category referenced by expenses must not be physically removed in a way that breaks historical integrity; use the applicable soft-delete/retention behavior or an explicit reassignment rule.

### 6.2 Expenses

Expense fields and relationships are defined in `data-model.md`. Core rules:

- Monetary values use `BigDecimal` in Java and an appropriate exact decimal type in MySQL. Never use binary floating-point for money.
- Minimum expense value: BRL 0.01.
- Description is required.
- Every active expense must reference a valid category in the same household, except explicitly defined import fallback cases.
- New expenses start as `PENDING`.
- Payment methods without a card (e.g. PIX or cash) must have no card reference.
- Credit-card payments require an eligible credit card; debit-card payments require an eligible debit card.
- A multi-installment purchase creates linked installments in the same transaction as the parent expense.
- Installment amounts must sum exactly to the purchase total. Distribute any cent remainder deterministically.
- Each installment has its own payment state. Paying one installment does not pay the others.
- Do not overwrite payment history when an expense is edited or canceled.
- Track creator and last editor where applicable.

### 6.3 Duplicate expense warning

A duplicate candidate is another expense in the same household with the same normalized description, amount, due date, and category.

- Duplicate detection is a warning only. It must never block saving.
- The creator receives a warning with options to continue or cancel.
- Other household members may receive an informational in-app notification; they do not approve or reject the expense.
- Duplicate detection is distinct from API idempotency.
- Do not create a unique database constraint on the candidate fields.

## 7. Cards, invoices, and installments

### 7.1 Card ownership types

Finora supports two distinct card ownership models:

1. **Personal card:** owned by a user and registered in that user's personal card registry. The owner may make it available in multiple households.
2. **Household-owned card:** created within a household and available to authorized members of that household. It is not added to the creator's personal card registry.

A personal card's availability in a household is an association to the personal card, not a duplicated card record. Keep card master data, household availability, and historical financial references conceptually separate.

### 7.2 Personal card permissions and lifecycle

- Only the personal card owner may edit or delete the personal card's master record.
- A household MEMBER must not edit/delete another user's personal card, even if granted generic household card-management capabilities.
- The owner controls making a personal card available or unavailable in a household.
- Removing availability prevents new use in that household but does not alter existing expenses, installments, invoices, or payment obligations.
- If the personal card owner leaves a household, the card becomes unavailable for new purchases there; existing historical and future installment obligations remain.
- Deleting a personal card prevents new use and re-sharing. It must not erase historical references or obligations.
- The same historical-preservation principle applies to household-owned cards.

### 7.3 Credit-card cycle and invoices

- Assign a purchase to an invoice cycle based on purchase date, closing day, and due day configured for the card.
- A purchase made on the closing day belongs to the next cycle.
- Closed invoices are frozen; later card configuration changes must not rewrite them.
- Handle month lengths and leap years deterministically.
- Ordinary non-card expenses use their own due dates and do not follow card billing cycles.
- Changing closing/due days requires a preview of affected purchases/installments and old/new totals, followed by explicit confirmation.
- Closed invoices remain unchanged. Future invoices may be recalculated.
- Preserve card configuration history and apply the confirmed change atomically (all-or-nothing).

### 7.4 Installments, payments, and refinancing

- Represent one purchase as a parent expense with linked installments.
- Present both the purchase total and installment breakdown (e.g. “6 installments”).
- Installment detail must expose purchase date, installment amount, invoice/cycle assignment, and future installments, including the final installment.
- Support full and partial credit-card invoice payments. The interface must show invoice total, amount paid, and remaining balance.
- Refinancing/renegotiation is manual only in V1. Do not calculate interest or rates automatically.
- Preserve original balance, paid amount, pending amount, agreement amount, history, and payment dates.
- Do not automatically move an unpaid balance into the next invoice.
- A refinanced amount is not a new card purchase.
- Advancing/anticipating installments preserves the original purchase and schedule history; future installments are marked as paid/anticipated according to the payment record, not deleted or rewritten.
- Deleting/deactivating a card does not cancel installments or invoice obligations. Example: a BRL 100 purchase in two installments continues to produce the two BRL 50 historical/future obligations even if the card is later deleted.

## 8. Household archive, deletion, retention, and import

### 8.1 Soft deletion of applicable records

For records eligible for soft deletion, store deletion state and metadata (`deleted`, `deleted_at`, `deleted_by`). Exclude deleted records from ordinary views and reports.

- A user with permission to manage the resource may restore it during the 15-day recovery period.
- Restoration cancels the pending purge.
- A subsequent deletion starts a new 15-day period.
- After 15 days, an automated process physically purges eligible soft-deleted records while preserving referential integrity.
- Deletion and restoration are separate audit events.

### 8.2 Account deletion

- Account deletion requests have a 15-day recovery/cancellation window.
- After that window, definitive deletion of eligible personal data begins, subject to applicable legal retention requirements.
- An OWNER of a shared household must transfer ownership before definitive account deletion.
- A MEMBER is removed from the household, but household financial records remain.
- If the user is the sole OWNER of a personal household, that household enters the archive lifecycle described below.

### 8.3 Household archive lifecycle

Archiving a household changes it to `ARCHIVED` and makes it read-only.

During the 15-day recovery window:
- The household can be viewed and recovered/reactivated, subject to plan capacity.
- No new expenses, members, or financial mutations are allowed.
- Import from the archived household is permitted only during this window.

After 15 days:
- The household must disappear from the user's accessible product experience.
- All access must be denied, including direct URLs and direct API requests. Backend authorization must enforce this; hiding navigation is insufficient.
- The user cannot view, recover, reactivate, or import from the expired household.
- Eligible original household data is physically deleted.
- An anonymized financial summary is retained.

The retained summary may contain aggregate totals and trends, category aggregates, paid/pending aggregates, and other non-identifying financial aggregates. Do not retain names, user identifiers, or other personal identifiers in something described as anonymized. The exact legal retention basis and fields retained must be reviewed against applicable privacy obligations before public launch.

### 8.4 Audit retention and privacy

Audit events are permanent and immutable through the application. The audit trail must preserve enough information to track **who acted, what action occurred, and what the action concerned**, including when the underlying business record is later purged.

Audit records must not depend on foreign keys to purgeable records for their continued readability. Store durable snapshots/references sufficient to identify the actor, action, timestamp, household/context, and subject of the action.

Do not silently weaken the requirement for exact traceability. At the same time, permanent audit retention must be reconciled with data minimization, account deletion, and applicable legal requirements. Before public launch, explicitly define which identifiers and event details may be retained, the legal basis, access controls, and any required pseudonymization. Do not claim that a record is anonymous if it still contains identifiable actor or subject information.

### 8.5 Import from archived household

V1 supports only importing expenses from an archived household into an active household during the source household's 15-day recovery window. This is not generic spreadsheet/file import.

- The user must have permission to view the source and create expenses in the destination.
- The user chooses **copy** or **move**.
- Preserve description, amount, purchase date, installment structure, and relevant payment history.
- Recalculate payment dates and invoice closing/cycle dates according to the destination card when applicable.
- Categories are mapped to global defaults or matching destination categories. If no match exists, import as `Sem Categoria`, editable later.
- Cards are household-context-specific. If the source card is unavailable in the destination, import as `Cartão Inválido`, editable later.
- Do not automatically transfer card ownership or household availability.
- Preserve the source record's historical integrity according to copy/move semantics; define the exact transactional behavior and audit events in the import use case before implementation.
- After the 15-day source window expires, import is impossible because the source household is inaccessible and its original data is purged.

## 9. Timezone and date handling

- Store event instants in UTC.
- Display instants using the user's configured timezone.
- Default timezone for Brazilian users: `America/Sao_Paulo`.
- Changing timezone must not alter historical instants.
- Calendar dates (birth dates, due dates, card closing days, and other date-only concepts) are not instants and must not shift during timezone conversion.
- Audit timestamps are instants stored in UTC; financial calendar rules use the relevant local calendar.

## 10. Notifications

V1 provides in-app notifications only. Categories:

- **Financial:** upcoming/due expenses, invoices, pending payments.
- **Collaboration:** new members, invitation activity, permission changes.
- **Security:** new access/session events and password changes.
- **System:** plan limits, household archive/recovery, and system notices.

Email and push notifications are deferred. Do not request device notification permissions or build push delivery in V1.

## 11. Persistence, transactions, and consistency

- Use MySQL with foreign keys, appropriate indexes, and Flyway migrations.
- Do not rely on automatic schema creation in production.
- Model household isolation explicitly for household-owned financial records.
- Use exact decimal columns for money.
- Create an expense and its installments in one transaction.
- If installment creation fails, do not persist a partial expense.
- Record payment and update the corresponding installment/invoice state in one transaction.
- Protect payment operations against duplicate request submission using appropriate idempotency/uniqueness mechanisms; this is separate from duplicate-expense warnings.
- Use transactional locking for capacity-sensitive invitation redemption and other concurrency-sensitive operations.
- Never silently recalculate or overwrite historical payments, closed invoices, or audit events.

## 12. Audit and application logging

Audit events and operational logs serve different purposes.

Audit events are durable business records and follow Section 8.4. Operational logs support diagnostics and must:
- Be structured and include a correlation/request identifier where possible.
- Never contain passwords, access/refresh tokens, cookies, or secrets.
- Avoid unnecessary personal and financial data.
- Avoid storing receipt content (receipts are out of V1).
- Provide health checks and centralized exception handling.
- Use environment-specific configuration and external secret management.

## 13. Frontend experience and design

### 13.1 Visual direction

Finora should communicate organization, trust, clarity, modernity, and approachability. Follow the approved visual direction:

- Green as the primary identity color.
- Light overall background.
- White rounded cards with subtle elevation/shadows.
- Clean charts and readable typography.
- Simple navigation.
- Semantic colors for income, expenses, alerts, and goals.
- Approved logo: green upward-trending chart icon; product name: **Finora**.

Reference design tokens:

| Token | Hex | Usage |
|---|---|---|
| `primary` | `#064B38` | Identity, navigation, primary actions |
| `primary-dark` | `#033629` | Hover and active states |
| `primary-light` | `#E4F5E9` | Highlight backgrounds |
| `success` | `#16A765` | Positive indicators and successful payments |
| `success-soft` | `#DDF4E5` | Positive cards |
| `background` | `#F6F8F6` | Main background |
| `surface` | `#FFFFFF` | Cards, panels, forms |
| `text-primary` | `#17211C` | Main text |
| `text-secondary` | `#68746C` | Supporting text |
| `border` | `#E4EAE5` | Borders and dividers |
| `danger` | `#E54848` | Errors and critical alerts |
| `danger-soft` | `#FCE7E7` | Expense/error surfaces |
| `warning` | `#F0A83B` | Upcoming due dates and warnings |
| `warning-soft` | `#FFF3D8` | Warning backgrounds |
| `accent` | `#8060D9` | Goals and special indicators |
| `accent-soft` | `#EEE8FF` | Goal cards |

Centralize tokens. Values may be refined only through a controlled visual review. Green represents positive balance/success/primary navigation; red represents expenses/negative values/errors; warning colors represent upcoming due dates; never rely on color alone.

### 13.2 Responsive behavior

Reference breakpoints (not rigid constraints):

| Device class | Width |
|---|---:|
| Small smartphone | 320–375 px |
| Smartphone | 376–767 px |
| Tablet | 768–1023 px |
| Desktop | 1024–1439 px |
| Large screen | 1440 px and above |

**Web:** adaptive sidebar, multi-column dashboard where space permits, full tables on wide screens, visible filters, and keyboard shortcuts where appropriate.

**Mobile:** bottom navigation, primarily single-column content, stacked cards, touch-friendly forms and controls, safe-area support, and keyboard behavior that never hides essential fields/actions.

The two platforms must support the same essential use cases. Layout and interaction composition may differ; financial rules must not.

### 13.3 Frontend architecture and API integration

Organize by feature. Conceptual areas:
- `core`: authentication, guards, interceptors, global configuration/services.
- `shared`: reusable components, pipes, directives, utilities.
- `layout`: sidebar, header, mobile navigation, containers.
- `features/auth`, `dashboard`, `expenses`, `categories`, `cards`, `households`.
- Future features such as income, goals, and reports remain unavailable until specified and implemented.
- `platform`: platform-specific adapters only when needed.

Frontend must:
- Consume only documented REST APIs.
- Centralize HTTP calls in services.
- Keep typed models aligned with DTO/OpenAPI contracts.
- Use an interceptor for authentication according to Section 4.
- Handle errors centrally.
- Implement only backend-supported pagination and filters.
- Never duplicate business rules or trust client-controlled authorization data.
- Refresh displayed data after successful mutations and avoid redundant calls.
- Protect private routes for user experience, but never treat route guards as authorization.
- Restrict displayed data to the active, authorized household.
- Handle session expiration safely.
- Never store passwords or log tokens.
- Not create functional screens that depend on nonexistent endpoints.
- Not show fake data as real production data.

Do not implement receipt upload/download flows in V1 because receipts are deferred.

### 13.4 Accessibility and performance

Accessibility:
- Adequate contrast, visible focus, keyboard navigation on Web, labeled fields, accessible icon names, understandable errors, screen-reader support for primary flows, comfortable touch targets, and reduced-motion support.
- Do not communicate state through color alone.

Performance:
- Lazy-load routes/features.
- Avoid unnecessary component rendering and redundant libraries.
- Paginate large lists and load details on demand.
- Optimize charts/assets and monitor bundle size.
- Provide feedback during long-running operations; do not leave the interface apparently frozen.

## 14. Testing and acceptance

### 14.1 Backend tests

Unit tests must cover domain rules such as monetary validation, installment calculation/distribution, status transitions, card/payment-method compatibility, category limits, permissions, plan limits, invitation concurrency, invoice cycles, archive expiry, import mapping, and duplicate warnings.

Integration tests must cover persistence/migrations, relationships, transaction boundaries, API endpoints, authentication/authorization, household isolation, session rotation/revocation, payments, and concurrent invitation redemption.

### 14.2 Frontend tests

Cover services and data transformations, form validators, pipes/utilities, presentation components, error handling, HTTP communication, interceptors, authentication flows, protected navigation, and form submission. Do not create receipt upload tests for a deferred feature.

End-to-end critical flows include registration/login, dashboard consultation, expense creation, installment consultation, payment marking, and household data isolation. Run desktop and mobile viewport tests and validate Web/Mobile builds for supported targets.

### 14.3 Definition of done

A feature/module is complete only when:
1. Approved requirements and business rules are implemented.
2. Input/domain validation is present.
3. Backend authorization is enforced where required.
4. Persistence and transaction behavior are correct.
5. Relevant unit and integration tests pass.
6. OpenAPI contracts are current.
7. Errors are standardized.
8. No sensitive data is exposed.
9. Acceptance criteria are verified.
10. Documentation/specification is updated.
11. No known blocking defects remain.
12. The implementation is committed before moving to the next authorized module.

## 15. Deferred decisions and implementation boundaries

The following are intentionally not specified as active V1 features: receipt storage/provider and limits; email/push delivery; offline writes and conflict resolution; SaaS billing; bank integrations; generic external import/export; and future income/goals/reporting modules. The PO/agent workflow may propose future work, but proposals are not approved requirements until explicitly accepted.

Do not invent missing business rules. If a contradiction or missing decision blocks a task, stop that task and request clarification. Do not broaden a module beyond its approved scope.
