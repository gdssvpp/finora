CREATE TABLE personal_card (
    id CHAR(36) NOT NULL,
    owner_user_id CHAR(36) NOT NULL,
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
    CONSTRAINT fk_personal_card_owner FOREIGN KEY (owner_user_id) REFERENCES app_user (id)
);

CREATE INDEX ix_personal_card_owner ON personal_card (owner_user_id);