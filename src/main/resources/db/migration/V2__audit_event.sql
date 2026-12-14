-- TASK-040 immutable audit events (data-model.md §8). No FK to purgeable business rows.
CREATE TABLE audit_event (
    id CHAR(36) NOT NULL,
    action VARCHAR(128) NOT NULL,
    subject_type VARCHAR(128) NOT NULL,
    actor_snapshot VARCHAR(2048) NOT NULL,
    household_snapshot VARCHAR(2048),
    subject_snapshot VARCHAR(2048) NOT NULL,
    detail_snapshot VARCHAR(4096),
    occurred_at TIMESTAMP(6) NOT NULL,
    correlation_id VARCHAR(64),
    PRIMARY KEY (id)
);

CREATE INDEX idx_audit_event_occurred_at ON audit_event (occurred_at);