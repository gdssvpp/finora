# TASK-033 — Read and mark in-app notifications

Origin: spec.md §10; data-model.md §7 | Epic: EP-08 | Status: Ready
Dependencies: TASK-004


## Context and objective

V1 notifications are in-app only. A user can list their own notifications and mark them read. Creating the product events is TASK-034.

## Functional requirements

- FR-1. A signed-in user can list notifications addressed to them, newest first.
- FR-2. They can mark one of their notifications read. The read instant is stored.
- FR-3. They cannot list or mark another user's notifications.
- FR-4. Each notification has a category of `FINANCIAL`, `COLLABORATION`, `SECURITY`, or `SYSTEM`, a title or safe message, and a created instant.

## Non-functional requirements

- NFR-1. The message payload contains no password, token, or secret.
- NFR-2. There is no email transport and no push transport in this task.

## Business rules

- BR-1. A notification does not grant permission to approve or reject a financial record.
- BR-2. Household-scoped notifications are still readable only by the recipient, and only if they may know about that household. If they have left the household, the baseline does not say to hide old notifications. Suggested answer: they can still read notifications already addressed to them, but the payload must not grow new household detail after they leave. Not a blocker for the inbox mechanics. Recorded as a non-blocking note: do not fetch live household secrets to render an old notification if membership has ended; render the stored safe payload only.

## Acceptance criteria

- AC-1. Given notifications for the signed-in user, when they list them, then they see only their own, with category, message, created time, and read state.
- AC-2. Given one unread notification of theirs, when they mark it read, then a read instant is stored and a second mark does not create a second notification.
- AC-3. Given another user's notification, when they try to list or mark it, then the server rejects the attempt and that notification stays unchanged.
- AC-4. Given the list and the logs, when they are inspected, then they contain no token or password.

## Edge cases and exceptions

- An empty inbox returns an empty list, not an error.
- Large lists are paginated. The contract documents the page size it supports (spec.md §3.4).

## Out of scope

- Email and push, including asking the device for push permission.
- Which events create notifications (TASK-034).

## Open questions

None that block the inbox. Membership-ended rendering is the note in BR-2; the safe stored payload is enough to implement.
