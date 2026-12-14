# TASK-047 — Baseline safety and persistence

Origin: spec.md §3.1, §3.4, §9, §11; AGENTS.md §6 and §7; constitution.md §3 | Epic: EP-01 | Status: Ready
Dependencies: none

## Context and objective

The repository is a Spring Boot 4.2.0 skeleton. Before any product task, the runnable baseline has to match rules that are already approved: secrets stay out of git, schema changes go through Flyway, and the capabilities named in the stack are actually present.

This task is Wave 0. Do not begin any other task until it is Done.

Checked against the tree on 2026-12-13. `finora.env` is already named in `.gitignore`. The rest of this task is still open: a database password is still in the tracked `application.properties`, `ddl-auto` is still `update`, the JDBC URL still sets `serverTimezone=America/Sao_Paulo`, there is no Flyway migration directory, validation, actuator, Flyway, and OpenAPI are not in `pom.xml`, and `/docs` is still gitignored. Do not print the password.

## Functional requirements

- FR-1. Committed configuration contains no database password, user secret, or other real credential. The running app reads those values from `FINORA_*` environment variables, loaded from `finora.env` as `AGENTS.md` §6 already requires.
- FR-2. `finora.env` is gitignored. A committed example file may exist only with placeholders, never with a real password.
- FR-3. Schema changes are Flyway migrations under `src/main/resources/db/migration`. Hibernate must not create or update the schema.
- FR-4. The project includes the approved capabilities that are missing today: Bean Validation, Actuator, Flyway, and OpenAPI/Swagger (`spec.md` §3.1, §11, §12; `AGENTS.md` §6).
- FR-5. Event instants persist as UTC (`spec.md` §9). The current datasource URL sets `serverTimezone=America/Sao_Paulo`. That setting must not remain as the way instants are stored.
- FR-6. Paths required by `AGENTS.md` §7 under `docs/` can be committed. Today `.gitignore` ignores `/docs`, which hides `docs/backlog/` and `docs/technical/`.

## Non-functional requirements

- NFR-1. Do not print, log, document, or commit the current database password or any replacement secret.
- NFR-2. Do not rewrite git history. The password is already in the tracked file `src/main/resources/application.properties`. Report that fact in the task handoff. History purge and password rotation stay with the human.
- NFR-3. Do not change the Spring Boot version. CX-001 is resolved at 4.2.0.
- NFR-4. Do not edit `AGENTS.md`. CX-002 leftovers belong to the human.

## Business rules

- BR-1. Production and any shared environment must not rely on Hibernate `ddl-auto` (`spec.md` §11, `AGENTS.md` §6). The current value is `update`. The delivered configuration does not use `update`, `create`, or `create-drop`.
- BR-2. `America/Sao_Paulo` remains the default display timezone for Brazilian users. It is not a license to store instants in that zone.

## Acceptance criteria

- AC-1. Given the tracked application configuration, when it is read, then it contains no real database password or other secret, and the datasource credentials are `${FINORA_*}` placeholders.
- AC-2. Given a `finora.env` file with local secrets, when ignore rules are checked, then Git ignores that file. `.env` alone is not sufficient, because that pattern does not match `finora.env`.
- AC-3. Given a database with no application tables, when the application starts, then Flyway applies the migrations and Hibernate has not created or altered tables.
- AC-4. Given the build file, when dependencies are listed, then validation, actuator, Flyway, and OpenAPI are present, and `mvn -DskipTests package` from the repository root succeeds.
- AC-5. Given a known UTC instant written and read back through the persistence setup, when the value is compared, then it is the same instant.
- AC-6. Given `docs/backlog/BACKLOG.md`, when Git ignore rules are checked, then the file is not ignored. `finora.env` remains ignored.
- AC-7. Given the handoff, when it is written, then it states that the old password was in the tracked `application.properties` and does not include the secret value. It does not rewrite history.

## Edge cases and exceptions

- If the app cannot start because MySQL is down, say "not verified" for the boot check and still show the configuration and the package result.
- An empty first Flyway migration is acceptable when no domain table is authorized yet. Do not create product tables for households, expenses, or users in this task.

## Out of scope

- Product endpoints, identity, households, and the visual shell.
- Changing Spring Boot from 4.2.0.
- Rewriting git history or rotating the database password. Tell the human that rotation is still required.
- Editing `AGENTS.md`.
- Choosing a new architecture or adding domain modules.

## Open questions

None. CX-002 path typos in `AGENTS.md` are not part of this task.
