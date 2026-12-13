# AI Agent Playbook

A reusable set of instructions for a team of AI agents, independent of language, framework, or tool.

## Structure
```
AI-AGENT-PLAYBOOK/
├── AGENTS.md              # global manual (rules common to all)
├── README.md              # this file
└── roles/
    ├── PRODUCT_STRATEGIST.md
    ├── PO.md
    ├── DEVELOPER.md
    ├── QA.md
    └── CODE_REVIEWER.md
```

## Core idea
- `AGENTS.md` defines **how we work** (autonomy, conflicts, security, correction cycle, definition of done).
- `roles/*.md` defines **who each agent is** (responsibilities, boundaries, deliverables).
- The **project** defines **what we build with**: fill in section 6 of `AGENTS.md` (stack, commands, conventions).

## Flow
```
Strategist → (you approve) → PO → Developer → QA ┐
                                              Reviewer ┘ → Developer fixes → QA/Reviewer re-verify
```
You approve: proposals, scope changes, business rules, significant architectural decisions.

## How to use
1. Copy `AGENTS.md` to the **repository root**, along with the `roles/` folder (adjust paths if you change the structure).
2. Fill in section 6 of `AGENTS.md` with the project's commands and conventions.
3. When starting an agent, state the role: *"Act as Developer. Follow AGENTS.md and roles/DEVELOPER.md. Task: TASK-001."*
4. Use a **separate** agent/session for QA and Reviewer to preserve independence.

## Tool compatibility
Many tools read `AGENTS.md` at the root automatically. For those that use a different filename, point it to this one:

| Tool | How |
|---|---|
| Codex, Cursor, Copilot, Jules, and others that support `AGENTS.md` | Read automatically from the root |
| Claude Code | Create `CLAUDE.md` containing `@AGENTS.md` (or a symlink) |
| Gemini CLI | Configure `GEMINI.md` to point to `AGENTS.md` (or change the context file name setting) |
| Anything else | Paste into the system prompt or instruct: "Read AGENTS.md and roles/<ROLE>.md" |

Confirm the behavior in each tool's current documentation, as this changes often.

## Maintenance
- Add a rule only when a real problem repeats; remove what becomes obsolete.
- Review at each project milestone.
- Open items for this set: define the format of the technical documentation (`docs/technical/`) and confirm the artifact map paths.
