-- TASK-013 member capability overrides (data-model.md §2 MemberPermission)

CREATE TABLE member_permission_override (
    id CHAR(36) NOT NULL,
    membership_id CHAR(36) NOT NULL,
    permission_key VARCHAR(64) NOT NULL,
    granted BOOLEAN NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_member_permission UNIQUE (membership_id, permission_key),
    CONSTRAINT fk_member_permission_membership FOREIGN KEY (membership_id) REFERENCES household_membership (id)
);