CREATE TABLE household_category (
    id CHAR(36) NOT NULL,
    household_id CHAR(36) NOT NULL,
    name VARCHAR(128) NOT NULL,
    name_normalized VARCHAR(128) NOT NULL,
    status VARCHAR(16) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_household_category_name UNIQUE (household_id, name_normalized),
    CONSTRAINT fk_household_category_household FOREIGN KEY (household_id) REFERENCES household (id)
);

CREATE INDEX ix_household_category_household_status ON household_category (household_id, status);