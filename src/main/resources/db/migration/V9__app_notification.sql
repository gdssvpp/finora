CREATE TABLE app_notification (
    id CHAR(36) NOT NULL,
    recipient_user_id CHAR(36) NOT NULL,
    household_id CHAR(36),
    category VARCHAR(32) NOT NULL,
    title VARCHAR(200) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    read_at TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_app_notification_recipient FOREIGN KEY (recipient_user_id) REFERENCES app_user (id)
);

CREATE INDEX ix_app_notification_recipient_created ON app_notification (recipient_user_id, created_at);