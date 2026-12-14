# TASK-041 — Read a household audit trail

Origin: spec.md §5.3, §8.4 | Epic: EP-11 | Status: Ready
Dependencies: TASK-010, TASK-013, TASK-040


## Context and objective

The owner can see the household audit trail. A member sees it only when the owner has granted audit visibility. Nobody can change the events.

## Functional requirements

- FR-1. The OWNER of a household can list that household's audit events.
- FR-2. A MEMBER cannot list them unless audit visibility was granted for that membership. The grant is the capability in the approved capability table (`AUDIT_VIEW` in the suggestion).
- FR-3. The list identifies who, what action, what subject, and when, from the snapshots in TASK-040.
- FR-4. There is no edit or delete operation on this trail.

## Non-functional requirements

- NFR-1. The server checks the household and the capability. A query parameter that claims audit access is ignored.
- NFR-2. Events from another household are not returned.
- NFR-3. The payload still excludes secrets (TASK-040).

## Business rules

- BR-1. Owner audit visibility is on by default and cannot be removed from the owner (spec.md §5.3).
- BR-2. Granting or revoking a member's audit visibility is itself audited (TASK-013).

## Acceptance criteria

- AC-1. Given the owner, when they list the household audit trail, then they receive that household's events and not another household's.
- AC-2. Given a member without the granted audit capability, when they list the trail, then the server rejects the request.
- AC-3. Given a member after the owner grants the capability from OQ-010, when they list the trail, then they receive the same household events the owner would.
- AC-4. Given any reader, when they attempt to change an event, then it is rejected (same guarantee as TASK-040).
- AC-5. Given the owner, when someone tries to remove the owner's audit visibility, then the owner's read in AC-1 still works.

## Edge cases and exceptions

- An archived household inside the recovery window may still be read by someone who already has audit visibility. After expiry, former members cannot read that trail in the product. The events stay stored.

## Out of scope

- A global admin console across all households. Not in the baseline.
- Editing events.

## Open questions

None. The owner can read the trail. A member can read it only with `AUDIT_VIEW`, which is denied by default and grantable. After expiry, the product denies the read and keeps the events.
