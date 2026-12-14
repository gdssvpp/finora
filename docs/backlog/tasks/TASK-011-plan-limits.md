# TASK-011 — Enforce plan limits

Origin: spec.md §5.2; data-model.md §2 | Epic: EP-03 | Status: Ready
Dependencies: TASK-010


## Context and objective

Each user has a plan that limits how many households they own, how many they join, and the total. Archived households do not consume those limits. Billing charges are out of scope; the limit rules are not.

## Functional requirements

- FR-1. Limits match the approved table.

| Plan | Maximum owned | Maximum joined | Maximum total |
|---|---:|---:|---:|
| Free | 1 | 1 | 2 |
| Medium | 3 | 2 | 5 |
| Premium | 5 | 5 | 10 |

- FR-2. Creating a household consumes an owned slot. Joining consumes a joined slot. Both count toward the total.
- FR-3. Archived households do not count toward owned, joined, or total.
- FR-4. The user stores the current plan as an enum: `FREE`, `MEDIUM`, `PREMIUM`. A plan catalog table stores what each plan offers, including the limits above. A new account starts as `FREE`. No app operation changes the enum. The human operator may change it with a direct database update. There is no in-app plan change in this version.

## Non-functional requirements

- NFR-1. The limit is enforced on the server at the moment of create or join, not only in the client.
- NFR-2. The three limit numbers are not duplicated as competing copies in the client. The client may display them; the server decides.

## Business rules

- BR-1. A failure because the **user** is over their plan is not the household-full message "Esse núcleo está cheio." That sentence is only for TASK-012.
- BR-2. Downgrade behavior when the plan later shrinks is TASK-017. This task enforces the current plan.
- BR-3. Ordinary operations that need a free slot stay blocked while the user is over the limit. Account, downgrade, and recovery flows stay available (spec.md §5.2). Those flows are TASK-016 and TASK-017.

## Acceptance criteria

- AC-1. Given a Free user who already owns one active household, when they create another, then the create is rejected and no household is added.
- AC-2. Given a Free user who already joined one active household, when they join another, then the join is rejected.
- AC-3. Given a user at their total limit, when they create or join, then the operation is rejected even if one of the separate owned or joined buckets still looks unused.
- AC-4. Given an archived household, when limits are evaluated, then that household is not counted.
- AC-5. Given a user whose plan enum is MEDIUM or PREMIUM, when the same actions are tried at those caps, then the table above is what rejects them.
- AC-6. Given a rejected create or join, when the response is shown, then it does not use the exact sentence "Esse núcleo está cheio."

## Edge cases and exceptions

- The total column equals owned + joined in the approved table. Enforce all three columns anyway, as specified.
- Reactivation of an archived household also consumes a slot and is tested in TASK-016.

## Out of scope

- Taking payment, invoices for the SaaS plan, or a payment provider.
- Member capacity inside one household (OQ-007).

## Open questions

Changing the plan enum is OQ-005b and is not part of this task. New accounts start as FREE.
