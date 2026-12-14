# TASK-034 — Create the specified in-app notifications

Origin: spec.md §6.3, §10 | Epic: EP-08 | Status: Ready
Dependencies: TASK-033


## Context and objective

The inbox needs senders. V1 creates in-app notifications for the situations the baseline names. It does not send email or push.

## Functional requirements

- FR-1. Financial: upcoming and due expenses, invoices, and pending payments, on the schedule in the 3-day and due-date schedule.
- FR-2. Collaboration: a new member joins, invitation generate/cancel/redeem, and a permission change. Recipients for invitation events are only the 3-day and due-date schedulea. The owner is a recipient of permission changes. Other active members are recipients of a new member and of a permission change that affects the household.
- FR-3. Security: a new session started, and a password change. Recipient is that user.
- FR-4. System: the user is over a plan limit or must regularize (TASK-017), and a household they belong to is archived or reactivated.
- FR-5. Duplicate-expense notices follow no notice to other members and never include an approve or reject action.
- FR-6. Every item uses one of the four categories and is stored for TASK-033.

## Non-functional requirements

- NFR-1. Payloads are safe messages. No tokens, passwords, or full card numbers.
- NFR-2. No email, no push, and no device permission prompt.

## Business rules

- BR-1. A notification is informational. It is not an authorization decision.
- BR-2. Do not notify for a feature that is out of V1 (receipts, bank import, billing charges).

## Acceptance criteria

- AC-1. Given an unpaid expense or invoice inside the 3-day and due-date schedule, when the schedule runs, then each approved recipient gets one in-app `FINANCIAL` notification, and a paid item does not.
- AC-2. Given a successful join, a permission change, or an invitation generate/cancel/redeem, when it commits, then an in-app `COLLABORATION` notification exists for the approved recipients.
- AC-3. Given a new login session or a password change, when it succeeds, then that user has an in-app `SECURITY` notification.
- AC-4. Given an archive, a reactivation, or a user left over their plan limit, when that state is reached, then the affected user has an in-app `SYSTEM` notification.
- AC-5. Given any of these notifications, when they are delivered, then no email is sent and no push permission is requested.
- AC-6. Given no notice to other members, when a warned duplicate is saved, then the member notice matches that answer and does not offer approval.

## Edge cases and exceptions

- A user with no eligible items gets nothing new. The job does not create empty notifications.
- Repeating the schedule does not create a second notification for the same user, item, and trigger day.

## Out of scope

- The inbox UI mechanics (TASK-033) and visual design (later experience tasks).
- Marketing messages.

## Open questions

- OQ-025 duplicate notices to other members.
- OQ-029 the upcoming lead time.
- OQ-029a who receives invitation notifications.
