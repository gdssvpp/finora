# TASK-013 — Customize member capabilities

Origin: spec.md §5.3, §7.2; data-model.md §2 | Epic: EP-03 | Status: Ready
Dependencies: TASK-010


## Context and objective

Membership alone does not grant every action. The owner can change a member's capabilities inside that household. The owner's own administrative capabilities cannot be removed. A household is never left without an administrator.

## Functional requirements

- FR-1. The server checks the caller's capability for the household and the operation on every protected action.
- FR-2. The owner can grant or revoke only the capabilities the approved capability table marks as changeable.
- FR-3. Permission changes are audited (TASK-040).
- FR-4. Capabilities apply to one household only.

## Non-functional requirements

- NFR-1. A client-supplied role or permission flag is not trusted.
- NFR-2. Personal-card master edits stay with the card owner even if a member has household card-management (spec.md §7.2). That exception remains even after OQ-010.

## Business rules

- BR-1. The owner always keeps member management, permission management, ownership transfer, and household settings.
- BR-2. Nobody, including the owner, can edit or delete an audit event.
- BR-3. Invitation generate, cancel, and reissue stay owner-only (spec.md §5.4), unless an accepted answer explicitly extends them. the approved capability table's suggestion does not extend them.
- BR-4. A new MEMBER starts with this default set. The owner may change only the rows marked changeable.

| Capability | MEMBER default | Owner may change it |
|---|---|---|
| Expense create, read, update, delete | Granted | Yes |
| Payment create, read | Granted | Yes |
| Payment delete or edit | Denied | No. Payments are append-only |
| Category read | Granted | No |
| `CATEGORY_MANAGE` | Denied | Yes |
| Household-card read | Granted | No |
| `CARD_MANAGE` (household-owned cards only) | Denied | Yes |
| Personal-card master edit/delete | Denied, even with `CARD_MANAGE` | No |
| Personal-card availability | Only the card's owner | No |
| `AUDIT_VIEW` | Denied | Yes |
| `MEMBER_MANAGE` | Denied | Yes |
| Generate, cancel, or reissue an invitation | Denied | No. Owner-only |
| Permission management, ownership transfer, household settings | Denied | No. Owner-only and not removable from the owner |
| Audit event edit/delete | Denied for everyone | No |

## Acceptance criteria

- AC-1. Given a member without a required capability, when they call that operation, then the server rejects it even if the client claims the capability.
- AC-2. Given an owner, when they try to remove their own ownership-admin capabilities, then the operation is rejected and those capabilities remain.
- AC-3. Given an owner and a member, when the owner changes a capability that OQ-010 allows, then later operations follow the new value and an audit event records the change.
- AC-4. Given a capability change in household A, when the same user acts in household B, then household A's change has no effect.
- AC-5. Given any user, when they try to edit or delete an audit event, then the operation is rejected.

## Edge cases and exceptions

- The last owner's admin rights cannot be stripped. Transfer (TASK-014) is the only approved way to change who the owner is.
- A member with generic card-management still cannot edit another person's personal card.

## Out of scope

- Ownership transfer mechanics (TASK-014).

## Open questions

None. The capability table is BR-4.
