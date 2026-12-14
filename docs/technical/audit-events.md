# Immutable audit events (TASK-040)

## Solicitação
Provide append-only business audit events with denormalized snapshots, UTC `occurred_at`, optional correlation id, and no application path to update or delete.

## Análise
Audit rows must survive purge of the subject entity. Snapshots are stored on the row (no required FK to purgeable tables). Writes participate in the caller transaction via `AuditEventWriter.append`.

## Solução
- Flyway `V2__audit_event.sql` creates `audit_event`.
- `com.finora.shared.audit`: entity (`@Immutable`, JPA listener blocks update/remove), `AuditEventWriter`, `IdentitySnapshot`, repository with save/find only.
- Household-scoped commands without `householdSnapshot` fail before insert. Detail text is scanned for obvious secret tokens.

## Testes
`ImmutableAuditEventTest` covers append/read, immutability, purge survival, household validation, secret rejection, and non-anonymous snapshots. Full suite: `mvn verify`.