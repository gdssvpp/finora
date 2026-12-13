# Finora — Project Constitution

**Version:** 1.0  
**Status:** Foundational project principles

## 1. Purpose

This constitution defines durable principles and non-negotiable constraints for the Finora project. It governs product and engineering decisions but does not replace the detailed product/technical requirements in `spec.md`, the domain structures in `data-model.md`, or agent operating instructions in `AGENTS.md`.

## 2. Product principles

1. **Financial correctness first.** Money, installments, payments, invoices, and balances must remain consistent and traceable.
2. **Privacy and security by default.** Access to household data is always authorized server-side; sensitive information is minimized and protected.
3. **Shared data belongs to its household.** A financial record is not owned by the device or merely by the person who entered it.
4. **Traceability is a core capability.** Relevant business actions must be auditable; audit events are immutable through the application.
5. **Explicit decisions only.** No agent or developer may invent business rules, silently resolve product ambiguity, or treat a proposal as approved.
6. **Incremental delivery.** Implement small, testable modules and do not proceed beyond the currently authorized scope.
7. **Consistent experiences.** Web and Mobile may differ in presentation, but must share the same financial rules and backend source of truth.

## 3. Engineering principles

- Prefer a modular monolith and clear domain boundaries over premature distributed architecture.
- Keep business rules in the backend/domain, not duplicated in the frontend.
- Keep API contracts explicit, documented, and backward-compatibility-aware.
- Use exact decimal arithmetic for monetary values; never use floating-point types for money.
- Use transactions for operations that must succeed or fail as a unit.
- Preserve historical financial facts; never silently rewrite closed invoices, completed payments, or audit history.
- Apply authorization to every protected backend operation. UI guards are not security controls.
- Write automated tests for relevant business rules, failure cases, isolation, and concurrency.
- Avoid unnecessary abstractions, dependencies, layers, and speculative features.
- Keep documentation aligned with approved behavior and actual implementation.
- Keep the domain independent of persistence and infrastructure concerns. Business rules must not directly access databases, execute SQL, or depend on persistence frameworks. Data access must be performed through application services and repository abstractions, with infrastructure providing the concrete implementations.

## Development Workflow and Quality Gates

- Every development task must be implemented in its own feature branch, created from the designated integration branch.
- Changes must be submitted through a Pull Request. Direct commits to protected branches are not allowed.
- Every Pull Request must pass the required automated checks before it can be merged.
- Relevant automated tests must be created or updated alongside implementation changes.
- QA validation and Code Review are independent quality gates. Both must approve the changes before integration.
- Failed validations must be documented with clear findings and returned to the Developer for correction.
- Corrections must be validated again before the Pull Request can be approved.
- The final merge requires explicit human approval.
- Deployments must use versioned, reproducible artifacts and support rollback.
- Production deployments must follow an explicitly approved release policy.

## 4. Scope and change control

- The approved `spec.md` and `data-model.md` define the current system baseline.
- A change to an approved business rule requires explicit product approval and corresponding documentation updates.
- Future ideas, mockups, agent suggestions, and roadmap entries are not implementation authorization by themselves.
- Deferred features must remain unavailable and must not be represented as implemented.
- When a requirement is contradictory, incomplete, or unsafe to implement correctly, pause the affected work and request a decision.

## 5. Quality gate

A module is not complete merely because code exists. It must satisfy its acceptance criteria, relevant tests, authorization requirements, persistence/transaction guarantees, documentation, and commit requirements before the next module begins.

## 6. Relationship to agent instructions

`AGENTS.md` owns agent-specific responsibilities, collaboration rules, workflow, handoffs, and tool-use instructions. This constitution applies to all contributors and agents; `AGENTS.md` must not weaken or contradict it.
