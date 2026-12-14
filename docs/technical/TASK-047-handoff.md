# TASK-047 handoff

Solicitação: Make the Spring Boot 4.2.0 skeleton safe to build on: no secrets in committed config, Flyway-owned schema, UTC instants, Validation/Actuator/Flyway/OpenAPI on the classpath, and `docs/` commitable.

Análise: The integration branch had already deleted `src/main/resources/application.properties` from HEAD. The first commit still contained a database password in that file. `.gitignore` still ignored `/docs`. Hibernate `ddl-auto` was not configured in the remaining tree, and the named starters were missing. Product tables are out of scope.

Solução:
- Replaced committed config with `application.yml` using `${FINORA_*}` placeholders and `optional:file:finora.env[.properties]`.
- Added `finora.env.example` with placeholders only.
- Removed `/docs` from `.gitignore`; kept `finora.env`.
- Set `spring.jpa.hibernate.ddl-auto=none` and `hibernate.jdbc.time_zone=UTC`.
- Added Flyway `V1__baseline.sql` (comment only), Validation, Actuator, Flyway, `flyway-mysql`, and springdoc-openapi 3.3.0 (chosen because that release is built on Spring Boot 4.2.0).
- Tests use H2 so `mvn verify` does not need MySQL. Decision: H2 is test-scoped only, to prove UTC round-trip and Flyway without a live database or Testcontainers.

Testes: `mvn clean verify` — BUILD SUCCESS. 9 tests, 0 failures. Human boot check: app started, Flyway created `flyway_schema_history`, `GET /actuator/health` returned `UP`.

Pending for the human: drop `utc_instant_probe` from local MySQL if it still exists (leftover from the first test run). Rotate the database password if the value in git history was reused.

## AC-7 — previous secret in git history

The old database password was in `src/main/resources/application.properties` in the pre-purge history. On 2026-12-13, after explicit human authorization, `git filter-repo` removed that path from all commits and `main` / `dev` were force-pushed to GitHub. The secret value is not repeated here.

Password rotation was not executed in this handoff. Rotate the MySQL credential if it still matches the removed value.
