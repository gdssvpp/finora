-- TASK-012 household invitation codes (data-model.md §2)

CREATE TABLE household_invitation (
    id CHAR(36) NOT NULL,
    household_id CHAR(36) NOT NULL,
    code_hash VARCHAR(64) NOT NULL,
    created_by CHAR(36) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    cancelled_at TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_household_invitation_hash UNIQUE (code_hash),
    CONSTRAINT fk_household_invitation_household FOREIGN KEY (household_id) REFERENCES household (id)
);

CREATE TABLE invitation_redemption_failure (
    id CHAR(36) NOT NULL,
    user_id CHAR(36) NOT NULL,
    attempted_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_invitation_failure_user FOREIGN KEY (user_id) REFERENCES app_user (id)
);

CREATE INDEX idx_invitation_failure_user_time ON invitation_redemption_failure (user_id, attempted_at);