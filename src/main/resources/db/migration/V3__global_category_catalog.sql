-- TASK-018 global default catalog and import-only system category (data-model.md §3).
CREATE TABLE global_category (
    id CHAR(36) NOT NULL,
    name VARCHAR(128) NOT NULL,
    display_order INT,
    kind VARCHAR(32) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_global_category_name UNIQUE (name)
);

INSERT INTO global_category (id, name, display_order, kind) VALUES
    ('00000000-0000-4000-8000-000000000001', 'Moradia', 1, 'DEFAULT'),
    ('00000000-0000-4000-8000-000000000002', 'Alimentação', 2, 'DEFAULT'),
    ('00000000-0000-4000-8000-000000000003', 'Transporte', 3, 'DEFAULT'),
    ('00000000-0000-4000-8000-000000000004', 'Saúde', 4, 'DEFAULT'),
    ('00000000-0000-4000-8000-000000000005', 'Educação', 5, 'DEFAULT'),
    ('00000000-0000-4000-8000-000000000006', 'Lazer', 6, 'DEFAULT'),
    ('00000000-0000-4000-8000-000000000007', 'Contas e serviços', 7, 'DEFAULT'),
    ('00000000-0000-4000-8000-000000000008', 'Compras', 8, 'DEFAULT'),
    ('00000000-0000-4000-8000-000000000009', 'Cuidados pessoais', 9, 'DEFAULT'),
    ('00000000-0000-4000-8000-00000000000a', 'Outros', 10, 'DEFAULT'),
    ('00000000-0000-4000-8000-00000000000b', 'Veículo', 11, 'DEFAULT'),
    ('00000000-0000-4000-8000-0000000000c1', 'Sem Categoria', NULL, 'IMPORT_ONLY');