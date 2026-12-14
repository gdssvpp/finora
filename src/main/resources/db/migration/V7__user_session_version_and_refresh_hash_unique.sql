-- Review: unique lookup for refresh_token_hash; optimistic locking on user_session.
ALTER TABLE user_session ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

CREATE UNIQUE INDEX uk_user_session_refresh_token_hash ON user_session (refresh_token_hash);