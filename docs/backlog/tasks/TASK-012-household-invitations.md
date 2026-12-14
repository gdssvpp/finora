# TASK-012 — Invite and join a household

Origin: spec.md §5.4; data-model.md §2 | Epic: EP-03 | Status: Ready
Dependencies: TASK-010, TASK-011


## Context and objective

Only the owner can issue a short-lived invitation code. An authenticated person redeems it to become a MEMBER. The code does not reserve a seat. Capacity is consumed only when the membership is created.

## Functional requirements

- FR-1. Only an OWNER can generate, cancel, or reissue a code for that household.
- FR-2. The code is cryptographically random and unpredictable, tied to exactly one household, valid for 15 minutes, and stored only as a hash. The shape `ak4-13b5-c192` in the baseline is an example of unpredictability, not a required pattern.
- FR-3. A household is full at 10 active members, including the owner. Until expiry, cancellation, or that cap, more than one person may redeem the same code. It is not single-use.
- FR-4. The redeemer must already be authenticated. If they are already a member, redemption does not create a second membership.
- FR-5. Before a code is validated successfully, the response reveals no household name, member list, or other household detail.
- FR-6. Generation, cancellation, and successful redemption are audited (TASK-040).

## Non-functional requirements

- NFR-1. Concurrent redemptions lock the household so two joiners cannot take the same last seat. Uniqueness of `(household, user)` is enforced.
- NFR-2. Failed redemptions are rate limited per 5 failed attempts per user within 15 minutes.
- NFR-3. A code for an archived household, or for a household that no longer accepts members, is invalid.

## Business rules

- BR-1. The new membership role is MEMBER, never OWNER.
- BR-2. Joining also fails when the user's own plan cannot accept another joined household (TASK-011). That failure is not the full-household message.
- BR-3. The only exact full-household message is: "Esse núcleo está cheio."

## Acceptance criteria

- AC-1. Given an owner, when they generate a code, then a member who is not the owner cannot generate, cancel, or reissue one, and only a hash is stored.
- AC-2. Given a valid code and an authenticated non-member, and the household is not full and the joiner's plan allows it, when they redeem, then they become a MEMBER.
- AC-3. Given two people redeeming the same code while two seats remain, when both succeed, then both are members.
- AC-4. Given one seat left and two concurrent redemptions, when both are attempted, then exactly one membership is created and the other response is the full-household message "Esse núcleo está cheio."
- AC-5. Given a code older than 15 minutes, or a cancelled code, or an archived household, when someone redeems it, then no membership is created and no household details are returned.
- AC-6. Given a person who is already a member, when they redeem a valid code, then they remain a single member.
- AC-7. Given an invalid code, when it is submitted, then the response does not include the household name or its members.
- AC-8. Given generation, cancellation, or successful redemption, when it commits, then an audit event exists for that action.

## Edge cases and exceptions

- No seat is held at generation time. If the household fills before redemption, the code stops working even if it has not expired.
- Reissue cancels the previous code immediately. A redemption of the cancelled code fails and reveals no household detail.

## Out of scope

- Email or push delivery of the code. The owner communicates the code outside the product in V1.
- Granting capabilities beyond the default member set (TASK-013).

## Open questions

None. The cap is 10. Failed redemptions are limited to 5 per user in 15 minutes. Reissue cancels the previous code.
