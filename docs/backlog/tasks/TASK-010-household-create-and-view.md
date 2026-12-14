# TASK-010 — Create and view households

Origin: spec.md §5.1, §5.3; data-model.md §2 | Epic: EP-03 | Status: Ready
Dependencies: TASK-004


## Context and objective

An authenticated user can create a household and becomes its owner. Financial data belongs to the household. Only members can see it. Plan limits on how many households they may own are TASK-011 and must not be skipped once OQ-005 is accepted; this task stays blocked so creation is not shipped without those limits.

## Functional requirements

- FR-1. Creating a household sets the creator as its only OWNER and the household as `ACTIVE`.
- FR-2. A member can list and open households they belong to.
- FR-3. A non-member cannot read the household, including by a direct identifier.
- FR-4. Name rules and editable settings are the approved name rule (required after trim, 1–80 characters, not unique).

## Non-functional requirements

- NFR-1. Authorization is enforced on the server for every read and write. A client-side guard is not sufficient.
- NFR-2. Creation is rejected when it would exceed the creator's owned-household limit (TASK-011). Do not implement creation without that check.

## Business rules

- BR-1. A user may belong to more than one household, subject to plan limits.
- BR-2. An active household always has an administrator. Creation satisfies that by assigning the creator as OWNER.
- BR-3. Household data is not owned by the device or by the person who later types a record.

## Acceptance criteria

- AC-1. Given an authenticated user inside their plan limit, when they create a household with a valid name, then the household is `ACTIVE` and they are its OWNER.
- AC-2. Given that membership, when they list households, then the new household is included.
- AC-3. Given a user who is not a member, when they request the household by its identifier, then the request is forbidden or hidden as not found, and no financial detail is returned.
- AC-4. Given a name rejected by the approved name rule (required after trim, 1–80 characters, not unique), when they create or rename, then the household is unchanged.
- AC-5. Given an owner and the settings allowed by OQ-006, when they update a setting, then the change is stored. A member who is not allowed to manage settings is rejected.

## Edge cases and exceptions

- Creating a household when the plan limit is already reached is rejected and creates nothing (the numbers come from TASK-011).
- Two households may share a display name if OQ-006 says names are not unique. Do not add uniqueness unless that answer requires it.

## Out of scope

- Invitations, permission grids, archive, and downgrade (TASK-012–017).
- Choosing how rows are stored.

## Open questions

- OQ-005 how a plan exists, because creation must enforce the owned-household limit.
- OQ-006 name rules and which settings exist.
