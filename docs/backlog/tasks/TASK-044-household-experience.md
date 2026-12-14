# TASK-044 — Household experience

Origin: spec.md §5, §13.2, §13.3 | Epic: EP-12 | Status: Ready
Dependencies: TASK-012, TASK-014, TASK-016, TASK-042


## Context and objective

A member can create a household, see the ones they belong to, invite, transfer ownership, and archive or reactivate, with the same rules on Web and Mobile. The client displays server decisions; it does not enforce plan or capacity limits by itself.

## Functional requirements

- FR-1. The signed-in user can run the household flows that are Ready on the server: create and view (TASK-010), limits (TASK-011), invitations (TASK-012), permissions (TASK-013), transfer (TASK-014), leave (TASK-015), archive and reactivate (TASK-016), and downgrade regularization (TASK-017).
- FR-2. The active household is explicit. Data on screen belongs to the household the server authorized for that request.
- FR-3. The full-household failure shows the exact sentence "Esse núcleo está cheio." Plan-limit failures do not use that sentence.
- FR-4. An archived household is visibly read-only. Actions that the server rejects are not presented as successful.

## Non-functional requirements

- NFR-1. Web and mobile viewports both complete the same flows. Layout may differ (sidebar versus bottom navigation).
- NFR-2. Labels are Brazilian Portuguese. The visual system is TASK-042.
- NFR-3. The client does not store a permission decision as if it outranked the server.

## Business rules

- BR-1. Only the owner sees invitation generation, in line with TASK-012. If the server rejects it, the client does not keep a locally created code.
- BR-2. Ownership transfer shows the before and after roles from the server response.

## Acceptance criteria

- AC-1. Given a user inside their plan limit, when they create a household on Web and on a 375-wide layout, then they see themselves as owner.
- AC-2. Given a non-member, when they use a direct household address, then they do not see its finances.
- AC-3. Given the household is full, when a joiner redeems a code, then they see "Esse núcleo está cheio." and they are not shown as a member.
- AC-4. Given an owner transfer that the server accepts, when it completes, then the screens show the new owner and the previous owner as a member.
- AC-5. Given an archived household inside the recovery window, when a member opens it, then they can view it and cannot save a new expense.
- AC-6. Given a server rejection, when the client receives it, then the previous private data stays as it was and no success message is shown.

## Edge cases and exceptions

- Invitation codes are not placed in a URL query that gets logged by analytics. The entry field is a normal form.
- Over-limit downgrade still allows the recovery flow to be opened (TASK-017).

## Out of scope

- Email delivery of invitation codes.
- Billing checkout.

## Open questions

None of its own. It inherits the open questions of TASK-010 through TASK-017.
