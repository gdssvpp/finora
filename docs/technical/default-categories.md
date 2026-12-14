# Global default categories (TASK-018)

## Solicitação
Seed the eleven Portuguese default categories plus import-only `Sem Categoria`, expose them for manual expense entry, and keep the catalog immutable through the application.

## Análise
One global catalog (BR-1); defaults do not consume the 20 custom slots per household. Household membership on the list API will tighten when household tasks land (documented on the operation).

## Solução
- Flyway `V3__global_category_catalog.sql` seeds `global_category` (`DEFAULT` vs `IMPORT_ONLY`).
- `CategoryCatalogService` and authenticated `GET /api/v1/categories` return defaults and `remainingCustomCategorySlots` (20 when no custom rows exist).

## Testes
`DefaultCategoryCatalogTest` and `mvn verify`.