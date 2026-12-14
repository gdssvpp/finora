# Wave 1 — platform contracts (TASK-001, TASK-002, TASK-003)

## API errors (TASK-001)

- JSON shape: `code`, `message`, `correlationId`, optional `fields[]` with `field` and `message`.
- Stable codes: `VALIDATION_ERROR`, `UNAUTHENTICATED`, `FORBIDDEN`, `NOT_FOUND`, `CONFLICT`, `INTERNAL_ERROR`.
- Correlation: request/response header `X-Correlation-Id`; generated when absent; copied into MDC key `correlationId`.
- Unknown routes and missing handlers return `NOT_FOUND` in the same shape.

## Health (TASK-002)

- Public endpoint: `GET /api/v1/health` → `{"status":"UP"}`.
- Documented in OpenAPI under tag `Platform`.

## Money and dates (TASK-003)

- Use `com.finora.shared.money.Money` (exact `BigDecimal`) for BRL amounts. Document API money fields with `@MoneyAmountSchema` (OpenAPI `string` / decimal).
- Sample contract: `GET /api/v1/platform/money-sample`.
- Calendar dates: `java.time.LocalDate` with `@JdbcTypeCode(SqlTypes.DATE)` on JPA attributes (see tests). Event instants: UTC (`hibernate.jdbc.time_zone=UTC`).
- Display zone for Brazilian users: `FinoraTime.DISPLAY_ZONE` (`America/Sao_Paulo`). Tests run with `-Duser.timezone=UTC` to avoid date-only drift.