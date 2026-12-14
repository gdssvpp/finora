# TASK-042 — Apply the visual system and app shell

Origin: spec.md §13.1, §13.2, §13.4 | Epic: EP-12 | Status: Ready
Dependencies: TASK-047

## Context and objective

Web and Mobile share one visual system: the approved Finora identity, tokens, and navigation shell. Screens that need financial data are later tasks and must not be filled with fake production numbers here.

## Functional requirements

- FR-1. The product name is Finora. The logo is the approved green upward-trending chart mark (the asset already in the repository under `images/logo.png` is the current approved file).
- FR-2. Color tokens match the approved table: `primary` `#064B38`, `primary-dark` `#033629`, `primary-light` `#E4F5E9`, `success` `#16A765`, `success-soft` `#DDF4E5`, `background` `#F6F8F6`, `surface` `#FFFFFF`, `text-primary` `#17211C`, `text-secondary` `#68746C`, `border` `#E4EAE5`, `danger` `#E54848`, `danger-soft` `#FCE7E7`, `warning` `#F0A83B`, `warning-soft` `#FFF3D8`, `accent` `#8060D9`, `accent-soft` `#EEE8FF`.
- FR-3. Tokens are centralized. A screen does not hard-code a second green for the same role.
- FR-4. Web shell: adaptive sidebar, light background, white rounded surfaces. Mobile shell: bottom navigation, single-column structure, touch-friendly controls, safe area respected.
- FR-5. User-visible shell labels are Brazilian Portuguese.
- FR-6. Navigation destinations that do not exist yet are absent. Do not show a working entry for income, goals, reports, receipts, or bank import.

## Non-functional requirements

- NFR-1. The approved stack is the Web and Mobile client in spec.md §3.2. This task does not choose a different one.
- NFR-2. Contrast, visible focus, labeled controls, and a reduced-motion path exist for the shell. State is not communicated by color alone.
- NFR-3. Touch targets on mobile are comfortable. The keyboard does not permanently cover the only way to leave a shell control.
- NFR-4. Reference widths: 320–375, 376–767, 768–1023, 1024–1439, and 1440 and above. The shell remains usable at 320 and at 1440. These are reference classes, not a pixel-perfect lock.
- NFR-5. No password or token is written to client logs.

## Business rules

- BR-1. Green is the primary identity. Red is for negative or error. Warning colors are for warning. The shell must still make those states clear without color.
- BR-2. Financial rules are not implemented in the client. This task has no financial rule to duplicate.

## Acceptance criteria

- AC-1. Given the shell on Web, when it is shown at 1440 and at 1024, then the sidebar pattern, the Finora name, the logo, and the approved primary color are visible.
- AC-2. Given the shell on a 375-wide mobile layout, when it is shown, then bottom navigation is usable, content is single column, and the safe area does not clip the navigation.
- AC-3. Given a token role such as danger, when it is rendered, then the color is the approved hex and a non-color cue is also present.
- AC-4. Given reduced motion is requested, when the shell animates, then it respects that preference.
- AC-5. Given the shell, when its labels and empty areas are read, then they do not present fabricated balances, expenses, or invoices as real data.
- AC-6. Given the shell, when navigation is listed, then income, goals, reports, receipt upload, and push-permission prompts are absent.
- AC-7. Given keyboard use on Web, when focus moves through the shell, then focus is visible.

## Edge cases and exceptions

- 320-wide layout still reaches the primary navigation and the product name.
- Token hex values change only through a later approved visual revision, not in this task.

## Out of scope

- Auth screens (TASK-043).
- Household, expense, and dashboard features (TASK-044–046).
- Implementing financial calculations in the client.

## Open questions

None.
