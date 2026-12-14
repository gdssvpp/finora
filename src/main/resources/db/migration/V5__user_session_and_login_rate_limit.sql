-- TASK-005 sessions and login rate limiting (data-model.md §1).
CREATE TABLE user_session (
    id CHAR(36) NOT NULL,
    user_id CHAR(36) NOT NULL,
    refresh_token_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    last_activity_at TIMESTAMP(6) NOT NULL,
    absolute_expires_at TIMESTAMP(6) NOT NULL,
    revoked_at TIMESTAMP(6),
    PRIMARY KEY (id)
);

CREATE INDEX idx_user_session_user_id ON user_session (user_id);

CREATE TABLE login_failure_counter (
    email_normalized VARCHAR(320) NOT NULL,
    failure_count INT NOT NULL,
    window_started_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (email_normalized)
);