# TASK-037 — Delete a user account

Origin: spec.md §8.2 | Epic: EP-10 | Status: Ready
Dependencies: TASK-004, TASK-014, TASK-016


## Context and objective

A user can ask to delete their account. They have a recovery window to cancel. After that, eligible personal data goes away, subject to legal retention. Shared household data is not destroyed just because one member leaves. The phrase "personal household" is OQ-038.

## Functional requirements

- FR-1. The signed-in user can request deletion and can cancel that request during the window from OQ-013.
- FR-2. What they can do during the window, besides canceling, is only a household whose only active member is that ownera. They must be able to cancel during the window.
- FR-3. On definitive deletion, a MEMBER is removed from each household and the household records remain.
- FR-4. An OWNER of a household that still has another member cannot be definitively deleted until ownership is transferred (TASK-014).
- FR-5. The sole-owner case follows a household whose only active member is that owner and then the archive lifecycle (TASK-016), not an immediate hard delete of finances.
- FR-6. All of the user's sessions are revoked when deletion is requested and again if it becomes definitive.

## Non-functional requirements

- NFR-1. Definitive deletion does not remove audit events that the retention rule still requires (TASK-040, OQ-034).
- NFR-2. Passwords and tokens are not written to logs while doing this.
- NFR-3. The request and the cancellation are audited.

## Business rules

- BR-1. Household financial records survive a member's deletion.
- BR-2. Legal retention can keep data that a product delete would otherwise remove. Do not claim the delete is absolute where OQ-034 says otherwise.
- BR-3. This is not household archive by itself, except for the sole-household outcome in OQ-038.

## Acceptance criteria

- AC-1. Given a signed-in user, when they request deletion, then a window starts and their sessions are revoked.
- AC-2. Given that request inside the window, when they cancel it, then definitive deletion does not run and they can use the account again.
- AC-3. Given the window has elapsed and they are only a MEMBER, when definitive deletion runs, then the memberships are gone and the household expenses remain for the remaining members.
- AC-4. Given they are OWNER and another member exists, when definitive deletion runs without a transfer, then it does not complete and the account deletion stays unresolved until they transfer.
- AC-5. Given a household whose only active member is that owner sole-household case, when definitive deletion runs, then that household enters the archive lifecycle and its finances are not hard-deleted in this step.
- AC-6. Given definitive deletion, when audit events required by TASK-040 are read by someone still allowed to read them, then those events still identify the action. They are not labeled anonymous (OQ-034).

## Edge cases and exceptions

- Canceling after the window is rejected.
- A second request during an open window follows OQ-038a.

## Out of scope

- Public-launch legal wording and cookie banners.
- Deleting another user as an administrator. Not in the baseline.

## Open questions

- OQ-013 how the window is measured.
- OQ-038 what "personal household" means.
- OQ-038a what the account may do during the window, and whether a second request moves the deadline.
