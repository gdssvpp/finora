# Open questions

Source baseline: `spec.md` v2.0, `data-model.md` v1.0, `constitution.md` v1.0, `AGENTS.md`.

The human answered these questions on 2026-12-13. The **Decisions** list is the only normative text. A later section keeps the original question for traceability. Where a suggested answer disagrees with Decisions, Decisions wins. No product question is still open. TASK-017 is out of this version because the plan enum is not changed in the app.

## Decisions

- OQ-001. Resolved. Password length is 8 to 20 characters. It must contain at least one letter, one digit, and one special character. A special character is any character that is not a letter and not a digit.
- OQ-002. Resolved. Trim and case-fold the email. Do not strip plus-tags or dots.
- OQ-003. Resolved. Birth date is optional. When it is present, it must be a real date, it must not be after the registration or edit calendar date in `America/Sao_Paulo`, and it must be at least 5 years before that date.
- OQ-004. Resolved. Name is required after trim, 1–120 characters, not unique.
- OQ-005 and OQ-005b. Resolved. The user has a plan enum: `FREE`, `MEDIUM`, `PREMIUM`. A plan catalog table stores what each plan offers, including the approved household limits. A new account starts as `FREE`. Nothing in the app changes the enum. For now only the human operator changes it with a direct database update. There is no in-app plan change and no downgrade flow in this version. No charge is collected.
- OQ-006. Resolved. Household name is required after trim, 1–80 characters, not globally unique. The only editable household setting in V1 is the name. Only the owner can rename.
- OQ-007. Resolved. 10 active members including the owner.
- OQ-008. Resolved. 5 failed logins for the same normalized email within 15 minutes. Generic failure. Success clears the count.
- OQ-009. Resolved. 5 failed redemptions per authenticated user within 15 minutes, without revealing whether the code or household exists.
- OQ-009a. Resolved. Reissue cancels the previous code immediately.
- OQ-010. Resolved. The capability table in this file is approved as written.
- OQ-011. Resolved. The new owner must be an active MEMBER of that household.
- OQ-012. Resolved. A member of a shared household may leave and the records stay. An owner who is not alone must transfer first. The only member leaves by archiving. Leave does not hard-delete finances.
- OQ-013. Resolved. 15 × 24 hours from the stored UTC instant.
- OQ-013a. Resolved. Only the OWNER archives, and only the OWNER reactivates, and only with plan capacity.
- OQ-014. Resolved. The ten default names in this file, in that order, plus `Veículo` as an eleventh default. `Moradia` is the category the human called Casa.
- OQ-015. Resolved. `Sem Categoria` is a system category outside the 20-slot cap. Import may use it. Manual create may not. It can be changed later.
- OQ-015a. Resolved. Uniqueness is trim, collapsed internal whitespace, and casefold. A custom name that matches a default or `Sem Categoria` is rejected.
- OQ-016. Resolved. Soft-delete, hide from new pickers, keep the historical reference, restore inside the window, do not physically purge while an expense still references it. No mass reassignment.
- OQ-017. Resolved. Credit closing day and due day are integers 1–31, clamped to the last day of a short month. Debit has no closing day, due day, or credit limit.
- OQ-018. Resolved. The cycle rule and the 10 March / 9 March example in this file are approved.
- OQ-019. Resolved. Only PIX, cash, credit card, and debit card.
- OQ-020. Resolved. The status model in this file is approved. No FIXED/VARIABLE in V1. Partial payment is invoice-only.
- OQ-021. Resolved. Scale 2, reject extra decimals, minimum 0.01 for amounts that move money, maximum 999999999.99. Optional credit limit may be 0.00.
- OQ-022. Resolved. Extra cents go to the earliest installments. 100.00 in 3 is 33.34, 33.33, 33.33.
- OQ-023. Resolved. A one-shot expense has no installment rows. Credit-card installments are 2–48, including when the category is Moradia or Veículo. A non-credit installment purchase is allowed only for Moradia or Veículo, from 2 to 500. Every other category is one-shot only. Casa means the default category Moradia. Veículo is its own default category.
- OQ-023a. Resolved. Installment 1 uses the given due date. Each next non-card installment is one calendar month later, clamped to the last day of the month. Credit-card dates follow OQ-018.
- OQ-024. Resolved. Duplicate comparison trims, collapses internal whitespace, and casefolds. Stored text may keep its original casing.
- OQ-024a. Resolved. Only expenses that are not canceled and not soft-deleted, in the same household.
- OQ-025. Resolved. Other members are not notified. Only the creator sees the warning. They still cannot be asked to approve it.
- OQ-026. Resolved. The edit and cancel rule in this file is approved.
- OQ-027. Resolved. The client sends an idempotency key for an invoice payment. The same key does not create a second payment. A different key is a different payment. The same key with a different invoice or amount is rejected. This is not the duplicate-expense warning.
- OQ-028. Resolved. The agreement takes the invoice's remaining balance out of what the invoice still collects. Later payments hit the agreement only. Prior invoice payments stay. No interest and no new card purchase.
- OQ-029. Resolved. One notice 3 calendar days before the due date in `America/Sao_Paulo`, and one on the due date if still unpaid.
- OQ-029a. Resolved. The owner is notified on generate, cancel, and redeem. Other active members are notified when someone actually joins, not when a code is generated.
- OQ-030. Resolved. No income. The dashboard measures in this file are approved.
- OQ-031. Resolved. Soft-delete applies to custom categories and expenses only, with the purge exception already written.
- OQ-032. Resolved. The anonymized summary keeps only the aggregates in this file. No names and no identifiers.
- OQ-033. Resolved. The human chose the suggestion: paid dates stay; only future unpaid due dates and an open destination cycle may be recalculated; copy leaves the source; move soft-deletes the source inside the window; one transaction.
- OQ-034. Resolved for now. Do not decide the legal identifier list in implementation. Public launch stays gated on that review. TASK-040 is not blocked.
- OQ-035. Resolved. Access token in the body for web and mobile. Web refresh is only the HttpOnly cookie. Mobile refresh is returned once in the body, stored in platform secure storage, and sent in a header, never in a URL. Cookie calls keep a CSRF defense.
- OQ-036. Resolved. V1 does not add a user timezone field. Display uses `America/Sao_Paulo` for everyone.
- OQ-037. Resolved. The signed-in user can edit name, birth date, and email. Email stays unique under OQ-002. Email change does not revoke sessions. Password change stays TASK-008. Timezone is not a field.
- OQ-038. Resolved. A personal household is one whose only active member is that owner. Definitive deletion archives it. A shared household requires a transfer first. A member is removed and the household data stays.
- OQ-038a. Resolved. During the deletion window the account can only cancel deletion and complete a required ownership transfer. A second request does not move the deadline.
- OQ-039. Resolved. On import, a source card that is not available in the destination is `Cartão Inválido`: a sentinel, not a real card, and not selectable for a new manual expense. Registering a real card requires at least the last 4 digits and an expiration date, plus the card fields already required for its type. The full card number is still never stored. A card becomes expired on the calendar day after its expiration date in `America/Sao_Paulo`. An expired card cannot be used for a new purchase. Existing obligations remain.
- OQ-040. Resolved. After expiry, former members cannot read that household's audit trail in the product. The events stay stored and are not deleted to hide the screen.
- CX-001. Resolved. Spring Boot 4.2.0.
- CX-002. Resolved. The human updated `AGENTS.md` §6 to the repository root: `mvn -DskipTests package`, `mvn verify`, `mvn spring-boot:run`, Flyway in `src/main/resources/db/migration`.

### OQ-005b — Who can change the plan enum

Status: Resolved  
Blocks: none. TASK-017 is out of this version.  
Source: the human's answer to OQ-005 specified the enum and the catalog table, and did not say whether the product can change the enum.

Question: In V1, can anyone change a user's plan enum, or does every account stay `FREE` until a later approved billing change?

Suggested answer: Every new account is `FREE`. Nothing in the V1 product changes the enum. TASK-017 stays out of this version. The catalog and the enum still exist so the limits are data, not hard-coded in a screen.

---

## Product gaps

### OQ-001 — Password policy

Status: Resolved  
Blocks: TASK-004, TASK-008  
Source: `spec.md` §4 requires email/password authentication and strong hashing. It does not define length, complexity, or rejection rules.

Question: What password rules must registration and password change enforce?

Suggested answer below is superseded. The approved rule is 8 to 20 characters, with at least one letter, one digit, and one special character (not a letter and not a digit). Store only a strong hash.

### OQ-002 — Email normalization

Status: Resolved  
Blocks: TASK-004, TASK-005  
Source: `data-model.md` §1: email is unique after normalization. The normalization steps are not defined.

Question: How is an email normalized before uniqueness and login comparison?

Suggested answer: Trim leading and trailing whitespace and compare case-insensitively (Unicode casefold). Do not remove plus-tags and do not strip dots from the local part. Two addresses that differ only by case are the same account.

### OQ-003 — Birth date

Status: Resolved  
Blocks: TASK-004  
Source: `data-model.md` §1 includes `birth_date` as date-only. `spec.md` does not say whether it is required or whether a minimum age applies.

Question: Is birth date required at registration, and is there a minimum age?

Suggested answer: Required. It must be a real past date-only value. No minimum age in V1. Legal review before public launch may add one (see OQ-034).

### OQ-004 — Person name

Status: Resolved  
Blocks: TASK-004, TASK-009  
Source: `data-model.md` §1 includes `name`. No length or character rules are specified.

Question: What are the validation rules for a person's name?

Suggested answer: Required after trim. Length 1–120 characters. No uniqueness constraint.

### OQ-005 — How a plan is assigned while billing is deferred

Status: Resolved  
Blocks: TASK-010, TASK-011, TASK-016, TASK-017  
Source: `spec.md` §5.2 defines Free, Medium, and Premium limits and the downgrade flow. `spec.md` §2.2 and §15 defer SaaS subscription billing. Nothing says how a user receives or changes a plan.

Question: In V1, how does a user get a plan, and can that plan change?

Suggested answer: Persist the three approved plans and enforce their limits. Every new account starts on Free. V1 has no payment collection and no billing provider. A user may switch among Free, Medium, and Premium inside the product without being charged; a downward switch runs the approved downgrade flow (TASK-017). This suggestion grants higher limits without payment, so it needs an explicit yes.

Alternative, if unpaid upgrades are not acceptable: only Free can be assigned in V1. Medium and Premium limits stay documented but unreachable, and TASK-017 stays blocked until billing is approved.

### OQ-006 — Household name and settings

Status: Resolved  
Blocks: TASK-010  
Source: `data-model.md` §2 includes `name`. `spec.md` §5.3 says the owner retains "household settings" but does not list those settings.

Question: What are the name rules, and which household settings can the owner change in V1?

Suggested answer: Name is required after trim, 1–80 characters, not globally unique. In V1 the only editable setting is the name. The owner can rename an active household. No other household settings exist until specified.

### OQ-007 — Household member capacity

Status: Resolved  
Blocks: TASK-012  
Source: `spec.md` §5.4 says a household can become full, that a code does not reserve a slot, and that if one slot remains only one of two concurrent redemptions succeeds. The message is fixed: "Esse núcleo está cheio." No maximum member count appears in `spec.md` or `data-model.md`. Plan limits cap how many households a user may own or join; they do not cap members inside one household.

Question: What is the maximum number of active members in one household, including the owner?

Suggested answer: 10 active members, including the owner. The number is not in the baseline; do not implement invitations until it is approved. Archived memberships do not occupy a slot. The joiner's own plan limit is a separate failure and must not reuse this message.

### OQ-008 — Login rate limit

Status: Resolved  
Blocks: TASK-005  
Source: `spec.md` §4 requires login rate limiting and does not define the threshold.

Question: After how many failed logins, for which key, and for how long are further attempts rejected?

Suggested answer: 5 failed attempts for the same normalized email within 15 minutes. While the window is open, further attempts for that email are rejected with a generic authentication failure (do not reveal whether the email exists). A successful login clears that email's failure count. This is separate from invitation rate limiting (OQ-009).

### OQ-009a — What reissue does to the previous code

Status: Resolved  
Blocks: the reissue part of TASK-012 only. Generate, cancel, and redeem stay blocked by OQ-007 and OQ-009 anyway.

Source: `spec.md` §5.4 allows the owner to reissue a code. It does not say whether the previous code remains valid.

Question: Does reissue invalidate the previous code?

Suggested answer: Yes. Reissue cancels the previous code immediately and creates a new 15-minute code. Two live codes for the same invitation are not allowed.

### OQ-009 — Invitation redemption rate limit

Status: Resolved  
Blocks: TASK-012  
Source: `spec.md` §5.4 requires rate-limited redemption and does not define the threshold.

Question: What rate limit applies to invitation-code redemption?

Suggested answer: 5 failed redemption attempts per authenticated user within 15 minutes. While limited, further attempts by that user fail without revealing whether a code, household, or membership exists.

### OQ-010 — Member capability matrix

Status: Resolved  
Blocks: TASK-013, TASK-041  
Source: `spec.md` §5.3. All authorized members have default CRUD on "standard financial resources." The owner may customize member capabilities, including `AUDIT_VIEW`, `MEMBER_MANAGE`, `CATEGORY_MANAGE`, `CARD_MANAGE`, and resource-specific create/read/update/delete. Invitation generation, cancellation, and reissue are owner-only (§5.4). Personal-card master data is owner-of-the-card only (§7.2). The owner's own admin capabilities cannot be removed.

Question: What is the complete default capability set for a MEMBER, and which of those capabilities may the owner grant or revoke?

Suggested answer:

| Capability | MEMBER default | Owner may change it for a MEMBER |
|---|---|---|
| Expense create, read, update, delete | Granted | Yes |
| Payment create, read | Granted | Yes |
| Payment delete or edit | Denied | No. Payments are append-only (`spec.md` §7.4, `data-model.md` §6) |
| Category read | Granted | No |
| `CATEGORY_MANAGE` (create, update, delete custom categories) | Denied | Yes |
| Household-card read | Granted | No |
| `CARD_MANAGE` (household-owned cards only) | Denied | Yes |
| Personal-card master edit/delete | Denied, even with `CARD_MANAGE` | No |
| Personal-card availability | Only the card's owner | No |
| `AUDIT_VIEW` | Denied | Yes |
| `MEMBER_MANAGE` (remove a member, view membership) | Denied | Yes |
| Generate, cancel, or reissue an invitation | Denied | No. Owner-only |
| Permission management, ownership transfer, household settings | Denied | No. Owner-only and not removable from the owner |
| Audit event edit/delete | Denied for everyone | No |

"Standard financial resources" means expenses and payment creation/reading. This table is approved. TASK-013 is Ready.

### OQ-011 — Who can become owner

Status: Resolved  
Blocks: TASK-014  
Source: `spec.md` §5.3 describes an atomic transfer. It does not say whether the new owner must already be a member.

Question: Who is an eligible new owner?

Suggested answer: An active MEMBER of that same household. Transfer to a non-member, to the current owner, or to someone outside the household is rejected. The household still has exactly one OWNER after the transfer.

### OQ-012 — Sole member leaves a household

Status: Resolved  
Blocks: TASK-015  
Source: `spec.md` §5.2 says a shared household must transfer ownership before the former owner leaves, and that a household with no other member may be archived. It does not define a voluntary "leave" action for the sole member. Account deletion is a different flow (OQ-039, TASK-037).

Question: What happens when the only member leaves an active household?

Suggested answer: A MEMBER of a shared household may leave; household records stay. An OWNER who is not the only member must transfer ownership first and then may leave as a MEMBER. The only member (the OWNER) may leave only by archiving the household, which starts the approved 15-day archive lifecycle. Leaving never hard-deletes financial data.

### OQ-013 — How the 15-day window is measured

Status: Resolved  
Blocks: TASK-016, TASK-036, TASK-037, TASK-038, TASK-039  
Source: `spec.md` §5.2, §8.1, §8.2, §8.3 use "15 days" and "15-day recovery window" for archive, soft-delete purge, account deletion, and import eligibility. They do not say whether this is elapsed time or calendar days in `America/Sao_Paulo`.

Question: When does a 15-day recovery or purge window end?

Suggested answer: 15 × 24 hours after the stored UTC instant (`archived_at`, `deleted_at`, or the account-deletion request instant). The window does not depend on the viewer's timezone. Restoration or reactivation is allowed strictly before that instant and rejected at or after it.

### OQ-013a — Who may archive or reactivate a household

Status: Resolved  
Blocks: TASK-016  
Source: `spec.md` §8.3 defines the archive lifecycle and does not name the actor. `spec.md` §5.3 keeps household settings with the owner.

Question: Who may archive an active household and who may reactivate it during the recovery window?

Suggested answer: Only the OWNER may archive. Only the OWNER may reactivate, and only when their plan has capacity (already required). A MEMBER cannot archive or reactivate.

### OQ-014 — Default category catalog

Status: Resolved  
Blocks: TASK-018, TASK-019  
Source: `spec.md` §6.1 and `data-model.md` §3 require global default categories. No names are listed.

Question: What are the V1 global default categories, in display order?

Suggested answer, as an initial Brazilian household set (not in the baseline; needs approval):

1. Moradia
2. Alimentação
3. Transporte
4. Saúde
5. Educação
6. Lazer
7. Contas e serviços
8. Compras
9. Cuidados pessoais
10. Outros
11. Veículo

They are system-owned, available to every household, do not count toward the 20 custom-category limit, and cannot be renamed or deleted by a household. A household may add custom categories with distinct normalized names.

### OQ-015 — `Sem Categoria`

Status: Resolved  
Blocks: TASK-018, TASK-025, TASK-039  
Source: `spec.md` §8.5 maps an unmatched imported category to `Sem Categoria`. `spec.md` §6.2 says every active expense must reference a valid category in the same household, except explicitly defined import fallbacks. The nature of `Sem Categoria` is not defined.

Question: Is `Sem Categoria` a system category, and may a manually created expense use it?

Suggested answer: It is one global system category, not one of the 20 custom slots, and households cannot rename or delete it. Manual expense creation cannot select it. Import may assign it. A later edit may replace it with a default or custom category. It is not the same as "Outros" if OQ-014 is accepted.

### OQ-015a — Custom category name normalization

Status: Resolved  
Blocks: TASK-019  
Source: `spec.md` §6.1 and `data-model.md` §3 require the normalized custom name to be unique inside the household. The steps are not defined.

Question: How is a custom category name normalized for uniqueness?

Suggested answer: Trim, collapse internal whitespace to a single space, and Unicode-casefold. The stored display name may keep the user's casing. A custom name that normalizes to a global default name, or to `Sem Categoria`, is rejected.

### OQ-016 — Removing a category that expenses use

Status: Resolved  
Blocks: TASK-019  
Source: `spec.md` §6.1: a category referenced by expenses must not be physically removed in a way that breaks history; use soft-delete/retention or an explicit reassignment rule. The choice is not made.

Question: When a custom category is deleted and expenses still reference it, what happens?

Suggested answer: Soft-delete it. It disappears from pickers for new expenses. Existing expenses keep the reference and the name that was current at deletion (snapshot the name on the expense or keep the row). It can be restored within the recovery window (OQ-013). Physical purge does not run while any expense still references it. No forced reassignment in V1. Global default categories cannot be deleted.

### OQ-017 — Closing day and due day values

Status: Resolved  
Blocks: TASK-020, TASK-021, TASK-024, TASK-029  
Source: `data-model.md` §4 has `closing_day` and `due_day` for credit cards. `spec.md` §7.3 says month lengths and leap years are handled deterministically, and a purchase on the closing day belongs to the next cycle. The allowed numeric range is not defined.

Question: Which integers are valid closing and due days?

Suggested answer: Any integer from 1 to 31 inclusive, required for credit cards, forbidden for debit cards. In a given month the effective day is the configured day, or the last day of that month when the month is shorter. Debit cards have no closing day, due day, or credit limit.

### OQ-018 — Invoice cycle algorithm

Status: Resolved  
Blocks: TASK-024, TASK-029, TASK-039  
Source: `spec.md` §7.3. Approved fragment: assignment uses purchase date, closing day, and due day; a purchase on the closing day belongs to the next cycle; closed invoices do not change when card configuration changes later. The cycle bounds and the due-date month are not defined.

Question: How is a purchase assigned to a cycle, and how is the invoice due date chosen?

Suggested answer (uses the effective day from OQ-017):

- A cycle closes on the effective closing day of a calendar month.
- Purchases on that effective closing date belong to the **next** cycle.
- All other purchases after the previous cycle's closing date, up to but not including the current closing date, belong to the current cycle.
- If the configured due day is greater than the configured closing day, the invoice is due on the effective due day of the closing month. Otherwise it is due on the effective due day of the following month. Equal days follow the "otherwise" rule, so the invoice is not due before it closes.
- Ordinary non-card expenses keep their own due dates and never enter a card cycle (already approved).

Example to confirm: closing day 10, due day 17, purchase on 10 March → next cycle, which closes on 10 April and is due on 17 April. Purchase on 9 March → cycle that closes on 10 March and is due on 17 March.

### OQ-019 — Payment methods

Status: Resolved  
Blocks: TASK-025  
Source: `spec.md` §6.2 names PIX, cash, credit card, and debit card as behaviors. It does not list the closed set.

Question: Which payment methods exist in V1?

Suggested answer: Exactly four: `PIX`, `CASH`, `CREDIT_CARD`, `DEBIT_CARD`. PIX and cash must have no card reference. Credit requires an eligible credit card. Debit requires an eligible debit card. No other method, including boleto or transfer, until specified.

### OQ-020 — Expense, installment, and partial-payment states

Status: Resolved  
Blocks: TASK-025, TASK-028, TASK-030, TASK-031  
Source: New expenses start as `PENDING` (`spec.md` §6.2). Each installment has its own payment state. Invoice statuses in `data-model.md` §6 include `OPEN`, `CLOSED`, `PARTIALLY_PAID`, and `PAID`. Full and partial **invoice** payments are required (`spec.md` §7.4). The product goal also says "full and partial payments" without limiting them to invoices. Parent expense statuses other than `PENDING` are not listed. `data-model.md` §5 includes expense `type` (`FIXED`, `VARIABLE`) only "if retained."

Question: Which statuses exist, and where are partial payments allowed?

Suggested answer:

- Partial payments apply only to a credit-card invoice. A single installment or a non-card expense is paid in full or not at all.
- Installment status is one of `PENDING`, `PAID`, `ANTICIPATED`, `CANCELED`.
- A non-installment expense is one obligation. Its status is `PENDING`, `PAID`, or `CANCELED`.
- A parent installment expense's status is derived: `CANCELED` if canceled; `PAID` when every installment is `PAID` or `ANTICIPATED`; `PARTIALLY_PAID` when at least one installment is `PAID` or `ANTICIPATED` and another is still `PENDING`; otherwise `PENDING`.
- `FIXED` / `VARIABLE` is not part of V1. Do not require, store, or show that type until a later approved change. This drops the optional field in `data-model.md` §5 for V1 rather than inventing behavior for it.

### OQ-021 — Money scale and maximum

Status: Resolved  
Blocks: TASK-025, TASK-026, TASK-030  
Source: Minimum expense value is BRL 0.01 (`spec.md` §6.2). Money is exact decimal. Scale and maximum are not defined. `credit_limit` is optional (`data-model.md` §4).

Question: How many decimal places are allowed, and what is the maximum monetary amount?

Suggested answer: Scale of exactly 2. Reject amounts with more than 2 decimal places instead of rounding them. Minimum for an expense total and for any installment or payment amount that moves money is 0.01. Maximum for a single monetary amount is 999999999.99. Optional credit limit, when present, uses the same scale and maximum and may be 0.00.

### OQ-022 — Installment cent remainder

Status: Resolved  
Blocks: TASK-026  
Source: `spec.md` §6.2: installment amounts must sum exactly to the purchase total, and any cent remainder is distributed deterministically. The direction of the distribution is not defined.

Question: Which installments receive the extra cents?

Suggested answer: Convert the total to cents. Base = total cents ÷ count (integer division). Remainder = total cents mod count. Installments 1 through remainder receive base + 1 cent. The rest receive base. Installment 1 is the earliest. Example: BRL 100.00 in 3 installments is 33.34, 33.33, and 33.33.

### OQ-023 — Installment count

Status: Resolved
The approved rule is in Decisions and in the section above. The suggestion under this heading is not the rule.  
Blocks: TASK-026  
Source: `spec.md` §6.2 and §7.4 require a parent expense plus linked installments for a multi-installment purchase. No minimum above 2 and no maximum are defined. `data-model.md` §5 says the total equals the sum of installments when an installment structure applies, so a one-shot expense need not have installments.

Question: Which installment counts are valid?

Suggested answer: A one-shot expense has no installment rows. An installment purchase has from 2 to 48 installments inclusive. Counts outside that range are rejected. Each installment number is unique from 1 to N.

### OQ-023a — Due dates of non-card installments

Status: Resolved  
Blocks: TASK-026  
Source: `data-model.md` §5 gives each installment a due date. `spec.md` §7.3 says non-card expenses use their own due dates and do not follow card cycles. It does not say how installment 2..N dates are derived.

Question: How are due dates assigned on a non-card installment purchase?

Suggested answer: Installment 1 uses the purchase due date. Each following installment is due one calendar month later. If that day does not exist in the month, use the last day of that month. Credit-card installment due dates are the invoice due dates from OQ-018 instead, once that answer is accepted.

### OQ-024 — Duplicate description normalization

Status: Resolved  
Blocks: TASK-027  
Source: `spec.md` §6.3: a duplicate candidate shares the same normalized description, amount, due date, and category in the same household. Normalization is not defined. Duplicate detection never blocks a confirmed save and must not become a unique constraint.

Question: How is a description normalized for duplicate comparison only?

Suggested answer: Trim, collapse internal whitespace to a single space, and Unicode-casefold. This key is not required to be the stored description. Amount, due date, and category must match exactly. Different households never match.

### OQ-024a — Which rows count as duplicate candidates

Status: Resolved  
Blocks: TASK-027  
Source: `spec.md` §6.3 says "another expense" and does not say whether canceled or soft-deleted expenses count.

Question: Which existing expenses are duplicate candidates?

Suggested answer: Only expenses that are not canceled and not soft-deleted, in the same household. Canceled, soft-deleted, and other-household expenses do not warn.

### OQ-025 — Duplicate notice to other members

Status: Resolved  
Blocks: TASK-027, TASK-034  
Source: `spec.md` §6.3: the creator receives a warning with options to continue or cancel. Other members "may" receive an informational in-app notification and do not approve or reject the expense.

Question: Is the informational notification to other members mandatory?

Suggested answer below is superseded. Other members are not notified. Only the creator sees the continue-or-cancel warning. Nobody else can approve or reject the expense. The warning itself is not a notification category change; use `FINANCIAL` for that member notice unless you replace this suggestion.

### OQ-026 — Edit and cancel

Status: Resolved  
Blocks: TASK-028  
Source: `spec.md` §6.2: do not overwrite payment history when an expense is edited or canceled. It does not say which fields remain editable, or what cancel does to unpaid installments.

Question: What may change on edit, and what does cancel do?

Suggested answer:

- While no payment exists against the expense or any of its installments, a permitted editor may change description, category, amount, due date, payment method, and card, still obeying method/card rules. Changing the amount or the installment count rebuilds the unpaid installment rows in the same transaction. The total and the installment sum still match (OQ-022).
- After any payment exists, only description and category may change.
- Cancel is allowed with update permission even when payments exist. Unpaid installments become `CANCELED`. Existing payment events, paid amounts, and paid or anticipated installments stay as historical records and are not rewritten. Cancel is a status, not the 15-day soft-delete (TASK-036).
- A canceled expense is excluded from ordinary upcoming views. Its payments remain in payment history.

### OQ-027 — Payment idempotency

Status: Resolved
The approved rule is in Decisions. The suggestion under this heading matches it.  
Blocks: TASK-030  
Source: `spec.md` §11: protect payment operations against duplicate submission; this is distinct from the duplicate-expense warning. `data-model.md` §6 allows an idempotency key. The client contract is not defined.

Question: How does a client identify a payment retry?

Suggested answer: The client sends an idempotency key (1–64 opaque characters) with each invoice payment. The same key, same actor, same invoice, and same amount returns the original payment and does not move money again. The same key with a different invoice or amount is rejected. Keys are not reused across invoices. Duplicate-expense warnings do not apply to this key.

### OQ-028 — Refinancing effect

Status: Resolved  
Blocks: TASK-032  
Source: `spec.md` §7.4 and `data-model.md` §6. Approved: manual only, no automatic interest, no automatic rollover into the next invoice, not a new card purchase, preserve original balance, paid amount, pending amount, agreement amount, history, and payment dates.

Question: When an agreement is recorded, what happens to the invoice's remaining balance?

Suggested answer: The agreement snapshots the invoice remaining balance at that moment. That remaining amount leaves the invoice's collectible balance (the invoice no longer expects that amount as an ordinary invoice payment) and becomes the agreement's original pending amount. Later payments against the agreement reduce the agreement's remaining amount and do not create a card purchase or a new installment. Prior invoice payments stay unchanged. V1 does not calculate interest, fees, or a new due schedule. Only a user who may create payments in that household may record the agreement.

### OQ-029 — Upcoming-notification lead time

Status: Resolved  
Blocks: TASK-034  
Source: `spec.md` §10 lists financial notifications for upcoming or due expenses, invoices, and pending payments. "Upcoming" has no lead time. Email and push remain deferred.

Question: How many days before a due date is an in-app "upcoming" notification created?

Suggested answer: One notification per recipient when the due date is 3 calendar days away in `America/Sao_Paulo`, and one on the due date if it is still unpaid. No notification for paid, canceled, or archived-household items. Recipients are active members who can read that expense or invoice. This suggestion is the whole V1 financial-notification schedule.

### OQ-029a — Who receives invitation notifications

Status: Resolved  
Blocks: TASK-034  
Source: `spec.md` §10 lists invitation activity under collaboration notifications and does not name recipients.

Question: Who is notified when an invitation is generated, cancelled, or redeemed?

Suggested answer: Notify the household OWNER on generate, cancel, and successful redeem. Do not notify every member when a code is generated. Redeem also creates the "new member" notification for other active members once the membership exists.

### OQ-030 — Dashboard measures, and income

Status: Resolved  
Blocks: TASK-035, TASK-038  
Source: `spec.md` §3.4 lists household summary, trends, category breakdown, upcoming expenses, and invoice information. `spec.md` §13.3 says income, goals, and reports stay unavailable until specified. `data-model.md` §8 lists "total income/expenses/balance" as a **potential** archive-summary field. Income is not a V1 module (`spec.md` §2.2, §15).

Question: What does the V1 dashboard show, and may any total be called income?

Suggested answer: No income, goals, or generic reports in V1. Do not label any figure as income. For the active household and a selected calendar month in the viewer's timezone, show: sum of expense totals with a due date in that month, sum still pending, sum paid in that month, breakdown by category, upcoming unpaid items inside the lead time from OQ-029, and open or partially paid invoice totals. Trends means the same expense totals for each of the previous 5 months plus the selected month (6 points). Empty months show zero. Archive summaries also omit income until income exists (replace the potential income field with expense and paid/pending aggregates only).

### OQ-031 — Which records are soft-deleted

Status: Resolved  
Blocks: TASK-036  
Source: `spec.md` §8.1 applies to "records eligible for soft deletion" and names the metadata `deleted`, `deleted_at`, `deleted_by`. It does not list the entities. Cards have their own lifecycle (`data-model.md` §4). Households use archive (`spec.md` §8.3). Audit events are never deleted through the application (`spec.md` §8.4).

Question: Which entities use the 15-day soft-delete and purge?

Suggested answer: Household custom categories (subject to OQ-016) and expenses. Not users (account deletion is TASK-037), not households (archive is TASK-016 and TASK-038), not audit events, not payments, not closed invoices, and not personal or household cards (those use the card lifecycle in TASK-023). Restoring an expense restores its installment structure. Purge must not break references that audit snapshots or historical payments still need; if a row cannot be removed without breaking that rule, it stays soft-deleted and is not shown in ordinary views.

### OQ-032 — Anonymized archive summary fields

Status: Resolved  
Blocks: TASK-038  
Source: `spec.md` §8.3 and `data-model.md` §8. Aggregates may remain after purge. Names, user identifiers, and other personal identifiers must not remain in anything described as anonymized. Exact fields need privacy review before public launch.

Question: Which aggregates are retained, and under what rule are they anonymous?

Suggested answer for the data, still subject to legal review before public launch: retain only currency-level totals with no names and no user, household, card, or expense identifiers — total expense amount, total paid, total pending at expiry, and monthly expense totals. Do not retain category names if a category name could identify the household; retain category totals only when the category is a global default. Do not call the summary anonymous if any identifier remains. Do not ship a public launch on this suggestion alone (OQ-034).

### OQ-033 — Import payment dates contradict preserved history

Status: Resolved  
Blocks: TASK-039  
Source: `spec.md` §8.5, both of the following:

> Preserve description, amount, purchase date, installment structure, and relevant payment history.

> Recalculate payment dates and invoice closing/cycle dates according to the destination card when applicable.

`data-model.md` §9 repeats both: preserve relevant payment history, and recalculate invoice/payment dates according to destination card rules. `spec.md` §8.5 also says the exact transactional behavior and audit events must be defined before implementation. `spec.md` §7.3 and §11 forbid silently rewriting historical payments.

Question: For an imported expense, which dates stay as history, and which are recalculated?

Suggested answer: Keep the source payment instants and paid amounts unchanged (they are history). Recalculate only **future unpaid** installment due dates and **open** destination invoice-cycle assignment when the destination card is a real credit card available in the destination household. Do not rewrite a payment date. If the card maps to `Cartão Inválido`, keep the source due dates and do not invent a cycle. Copy leaves the source expense in place. Move soft-deletes the source expense (it can be restored only while the source archive window is still open) and does not delete payment history on the source; the destination receives its own expense and its own copied payment records, marked with import provenance so dashboards can tell they were imported. One transaction: destination rows and, for move, the source soft-delete, plus audit events on both households. If any step fails, nothing is committed.

This suggestion picks a side of a real contradiction. It is not approved until you say so.

### OQ-034 — Audit identifiers and public launch

Status: Resolved  
Blocks: public launch. Does **not** block TASK-040, which only requires snapshots sufficient to identify actor, action, and subject.  
Source: `spec.md` §8.4 and `data-model.md` §8. Traceability of who, what, and which subject is required, including after purge. The same sections require a privacy/legal reconciliation before public launch and forbid calling identifiable audit data anonymous.

Question: Which identifier fields may audit events retain after account deletion, and what is the legal basis?

Suggested answer: Do not decide this inside implementation. Before any public launch, name the retained fields, the legal basis, who can read them, and any pseudonymization. Until that review, TASK-040 may store snapshots that meet the traceability rule, must not claim those snapshots are anonymous, and must not include passwords, tokens, or secrets.

### OQ-035 — Mobile refresh token versus the web cookie

Status: Resolved  
Blocks: TASK-005, TASK-006, TASK-007, TASK-043  
Source: `spec.md` §4. Web stores the refresh token in an HttpOnly, Secure, appropriately configured SameSite cookie, with CSRF defenses, and keeps the access token in memory where practical. Mobile uses platform secure storage. The API shape that delivers the refresh token to mobile without a browser cookie is not specified. Both clients use the same backend.

Question: How does the mobile client receive and present the refresh token?

Suggested answer: Login and refresh always return the access token in the response body. Web also sets the refresh token only in the HttpOnly cookie and does not put it in the JSON body. Mobile receives the refresh token once in the JSON body and stores it in platform secure storage; mobile sends it on refresh in a header, not in a URL. Cookie-based refresh and logout require a CSRF defense. Header-based mobile refresh does not use that cookie. Logout and rotation rules are the same for both. Never log either token.

### OQ-036 — User timezone

Status: Resolved  
Blocks: TASK-009  
Source: `spec.md` §9: display instants in the user's configured timezone; default `America/Sao_Paulo`; changing timezone must not alter historical instants; date-only values must not shift. `data-model.md` §1 does not include a timezone attribute. This is a gap between two approved documents, not a license to add the field quietly.

Question: Where is the user's timezone stored, and may they change it?

Suggested answer: Add `timezone` to the user profile, IANA name, default `America/Sao_Paulo` on registration. The user may change it later. Stored instants and date-only values do not change when they do. Display converts instants only. Approve this as an explicit data-model addition before TASK-009 is Ready.

### OQ-037 — Profile edits

Status: Resolved  
Blocks: TASK-009  
Source: `spec.md` §3.4 lists "current-user profile" and does not say which fields are editable. Email is the login identifier (`spec.md` §4).

Question: Which profile fields can the signed-in user change?

Suggested answer below is superseded. The user can edit name, birth date, and email. There is no timezone field. Email change does not revoke sessions. Password change is TASK-008, not a profile-field edit. The user can always read their own name, email, birth date, timezone, and account status.

### OQ-038 — "Personal household" on account deletion

Status: Resolved  
Blocks: TASK-037  
Source: `spec.md` §8.2: "If the user is the sole OWNER of a personal household, that household enters the archive lifecycle." "Personal household" is not defined. Shared-household owners must transfer ownership before definitive deletion. A MEMBER is removed and household records remain.

Question: What is a personal household in that sentence?

Suggested answer: Any household whose only active member is that user (they are its OWNER). It is not a separate household type. On definitive account deletion, each such household enters the archive lifecycle. If they are OWNER and another member exists, definitive deletion is refused until ownership is transferred. If they are MEMBER, definitive deletion removes the membership and leaves the household data.

### OQ-038a — Account state during the deletion window

Status: Resolved  
Blocks: TASK-037  
Source: `spec.md` §8.2 defines a 15-day cancellation window and does not say whether the account stays fully usable.

Question: What can the user do after requesting deletion and before the window ends, and does a second request move the deadline?

Suggested answer: The account can only cancel the deletion request and complete an ownership transfer that definitive deletion still requires. A second request does not move the original deadline.

### OQ-040 — Audit read after household expiry

Status: Resolved  
Blocks: the post-expiry part of TASK-041 only. Owner read during the household's life is already specified.

Source: `spec.md` §8.3 denies all access after the archive window, including direct API requests. `spec.md` §8.4 says audit events survive purge. It does not say whether a former member can still open the trail.

Question: After the household has expired and original data is gone, can anyone read its audit trail in the product?

Suggested answer: No. Former members get the same denial as any other household access. The events remain stored for the retention review in OQ-034. Do not delete them to satisfy the denial.

### OQ-039 — `Cartão Inválido`

Status: Resolved
The approved rule is in Decisions, including last 4 digits, expiration, and the import sentinel. The suggestion under this heading is not the full rule.  
Blocks: TASK-039, TASK-025  
Source: `spec.md` §8.5: if the source card is unavailable in the destination, import as `Cartão Inválido`.

Question: What is `Cartão Inválido` in the destination household?

Suggested answer: A system sentinel, not a personal card and not a household-owned card. It cannot be selected for a new manual expense, has no cycle, and is not shared back into a personal registry. Imported rows may reference it until a permitted editor assigns a real eligible card. It is not deletable as a user card.

---

## Conflicts

### CX-001 — Spring Boot version

Status: Resolved  
Resolution: The human updated `AGENTS.md` §6 to Java 21 and Spring Boot 4.2.0. That matches `pom.xml`. No task may change this version.

### CX-002 — Commands and paths in AGENTS.md §6

Status: Resolved  
Resolution: The human corrected `AGENTS.md` §6 to the root layout: `mvn -DskipTests package`, `mvn verify`, and `mvn spring-boot:run` from the repository root; Flyway at `src/main/resources/db/migration`; `finora.env` and `/docs` policy aligned with TASK-047. The local setup doc path remains a pointer until TASK-047 adds the file.

---

## Non-blocking records

Assumption: user-facing product copy is Brazilian Portuguese (`spec.md` header). The only strings that are acceptance criteria by themselves are the ones the spec quotes or names: "Esse núcleo está cheio.", `Sem Categoria`, `Cartão Inválido`, and the product name Finora. Other safe messages may vary in wording if the meaning matches the criterion.

Assumption: images under `images/` were not used as requirements. The approved visual source is `spec.md` §13.

`data-model.md` §11: the logical model is not a mandate to create every table in the first iteration. Task order in `BACKLOG.md` is the sequencing. Concrete tables, indexes, and migrations stay with the Developer and must satisfy the invariants cited by each task.
