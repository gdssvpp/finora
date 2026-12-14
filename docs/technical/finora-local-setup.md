# Finora local setup

## Prerequisites

- Java 21
- Maven (or the repository wrapper)
- MySQL listening locally when you run the application

## Secrets

Copy `finora.env.example` to `finora.env` at the repository root and fill in real values. Git ignores `finora.env`. Do not put credentials in `application.yml`. Do not set `spring.jpa.hibernate.ddl-auto` in `finora.env`; Flyway owns the schema.

`spring.config.import` loads `finora.env` as a properties file. Datasource values are `${FINORA_DATASOURCE_URL}`, `${FINORA_DATASOURCE_USERNAME}`, and `${FINORA_DATASOURCE_PASSWORD}`.

The JDBC URL in the example uses `serverTimezone=UTC`. Instants are stored in UTC (`hibernate.jdbc.time_zone=UTC`). Display for Brazilian users stays `America/Sao_Paulo`; that is not a persistence timezone.

`finora.env.example` uses `useSSL=false` and `allowPublicKeyRetrieval=true` for local MySQL only. Do not reuse that URL for remote or shared databases without TLS and without public-key retrieval.

## Schema

Flyway owns the schema (`src/main/resources/db/migration`). Hibernate `ddl-auto` is `none`. Do not enable `update`, `create`, or `create-drop`.

The first migration is an empty baseline. Product tables arrive in later tasks.

## Commands

From the repository root:

```text
mvn -DskipTests package
mvn verify
mvn spring-boot:run
```

OpenAPI UI is available at `/swagger-ui.html` when the app is running (Spring Security still protects endpoints until later identity tasks).
