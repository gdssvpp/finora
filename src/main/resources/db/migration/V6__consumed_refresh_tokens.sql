-- TASK-006 refresh rotation reuse detection.
CREATE TABLE consumed_refresh_token (
    token_hash VARCHAR(64) NOT NULL,
    session_id CHAR(36) NOT NULL,
    consumed_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (token_hash)
);

CREATE INDEX idx_consumed_refresh_session_id ON consumed_refresh_token (session_id);