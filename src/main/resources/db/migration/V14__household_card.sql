CREATE TABLE household_card (
    id CHAR(36) NOT NULL,
    household_id CHAR(36) NOT NULL,
    name VARCHAR(120) NOT NULL,
    card_type VARCHAR(16) NOT NULL,
    last_four_digits CHAR(4) NOT NULL,
    expiration_date DATE NOT NULL,
    closing_day TINYINT,
    due_day TINYINT,
    credit_limit DECIMAL(12, 2),
    status VARCHAR(16) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_household_card_household FOREIGN KEY (household_id) REFERENCES household (id)
);

CREATE INDEX ix_household_card_household ON household_card (household_id);