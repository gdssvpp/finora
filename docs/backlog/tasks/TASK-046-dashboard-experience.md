# TASK-046 — Dashboard experience

Origin: spec.md §13, §14.2 | Epic: EP-12 | Status: Ready
Dependencies: TASK-035, TASK-042


## Context and objective

The household dashboard shows the approved summary on Web and Mobile. Charts are readable, semantic colors are not the only cue, and income or goals are absent until a future approved module exists.

## Functional requirements

- FR-1. The dashboard shows exactly the measures TASK-035 returns for the selected household and month.
- FR-2. Web uses the wider layout where space allows (multi-column, visible filters). Mobile stacks the same information.
- FR-3. Upcoming items and invoice information from OQ-030 are visible without opening a debugger.
- FR-4. Empty months show the zero state from TASK-035, not sample data.

## Non-functional requirements

- NFR-1. Charts and status chips use the tokens from TASK-042 and a non-color cue (text, icon, or pattern).
- NFR-2. The dashboard does not call an endpoint that is not in the contract.
- NFR-3. Switching household refetches that household only. Stale numbers from the previous household are not left on screen as current.

## Business rules

- BR-1. No income, goals, or generic report module is shown (spec.md §13.3), unless OQ-030 is replaced with an answer that adds them. The current suggestion does not.
- BR-2. The client does not recompute totals differently from the server. If a displayed sum is derived, it uses the figures the server sent.

## Acceptance criteria

- AC-1. Given TASK-035 data for a month, when the member opens the dashboard on a 1440-wide Web layout and on a 375-wide layout, then both show the same figures.
- AC-2. Given a switch to another household, when the dashboard loads, then the previous household's figures are gone.
- AC-3. Given a negative or warning amount, when it is shown, then color matches the token role and a text cue states the meaning.
- AC-4. Given an empty month, when it is shown, then zeros are shown and no demo transaction appears.
- AC-5. Given the navigation and the dashboard, when they are inspected, then there is no income module, goals module, or report builder.

## Edge cases and exceptions

- A forbidden household shows the server error, not an empty dashboard that looks like zero activity.
- Reduced motion applies to chart animation (TASK-042).

## Out of scope

- Building the summary API (TASK-035).
- Export and print layouts. Not in the baseline.

## Open questions

- OQ-030 which figures exist. The layout task cannot choose them.
