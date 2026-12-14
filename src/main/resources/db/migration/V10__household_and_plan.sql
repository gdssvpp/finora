-- TASK-010 / TASK-011: households, membership, plan catalog (data-model.md §2)

ALTER TABLE app_user
    ADD COLUMN plan_code VARCHAR(16) NOT NULL DEFAULT 'FREE';

CREATE TABLE plan_catalog (
    code VARCHAR(16) NOT NULL,
    max_owned_households INT NOT NULL,
    max_joined_households INT NOT NULL,
    max_total_households INT NOT NULL,
    PRIMARY KEY (code)
);

INSERT INTO plan_catalog (code, max_owned_households, max_joined_households, max_total_households) VALUES
    ('FREE', 1, 1, 2),
    ('MEDIUM', 3, 2, 5),
    ('PREMIUM', 5, 5, 10);

CREATE TABLE household (
    id CHAR(36) NOT NULL,
    name VARCHAR(80) NOT NULL,
    status VARCHAR(16) NOT NULL,
    created_by CHAR(36) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    archived_at TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_household_created_by FOREIGN KEY (created_by) REFERENCES app_user (id)
);

CREATE TABLE household_membership (
    id CHAR(36) NOT NULL,
    household_id CHAR(36) NOT NULL,
    user_id CHAR(36) NOT NULL,
    role VARCHAR(16) NOT NULL,
    joined_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_household_membership_household_user UNIQUE (household_id, user_id),
    CONSTRAINT fk_household_membership_household FOREIGN KEY (household_id) REFERENCES household (id),
    CONSTRAINT fk_household_membership_user FOREIGN KEY (user_id) REFERENCES app_user (id)
);

CREATE INDEX idx_household_membership_user ON household_membership (user_id);