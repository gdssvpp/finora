# TASK-018 — Provide global default categories

Origin: spec.md §6.1, §8.5; data-model.md §3 | Epic: EP-04 | Status: Ready
Dependencies: TASK-001, TASK-047


## Context and objective

Every household can classify expenses with the same global default categories. Custom categories are TASK-019. Import needs `Sem Categoria` (OQ-015), which is not assumed to be one of the defaults.

## Functional requirements

- FR-1. The system provides these defaults, in order, to every household: Moradia, Alimentação, Transporte, Saúde, Educação, Lazer, Contas e serviços, Compras, Cuidados pessoais, Outros, and Veículo. Moradia is the category used when a rule says Casa.
- FR-2. A household member who can read categories can see those defaults.
- FR-3. A household cannot rename or delete a global default.
- FR-4. `Sem Categoria` exists only as a system category outside the 20-slot cap, usable on import and not on manual create.

## Non-functional requirements

- NFR-1. Defaults do not count toward the 20 custom categories per household.
- NFR-2. Names shown to users are Brazilian Portuguese, as approved in the catalog.

## Business rules

- BR-1. There is one global catalog, not a copied editable set per household.
- BR-2. An expense may reference a default category. Historical integrity of that reference is TASK-019 and TASK-036.

## Acceptance criteria

- AC-1. Given any household, when a member lists categories, then the ten approved default categories are present.
- AC-2. Given a member, when they try to rename or delete a default, then the catalog is unchanged.
- AC-3. Given the custom-category limit, when only defaults exist, then the household still has 20 custom slots available.
- AC-4. Given a manual expense form, when categories are listed, then `Sem Categoria` is not offered.

## Edge cases and exceptions

- A new household does not start with zero categories. The defaults are already available.

## Out of scope

- Custom category CRUD (TASK-019).
- Inventing names that OQ-014 did not accept.

## Open questions

None. The eleven names are FR-1. `Sem Categoria` is import-only and is not one of those eleven.
