package com.finora.household;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "member_permission_override")
public class MemberPermissionOverride {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @Column(name = "membership_id", nullable = false, length = 36)
    private UUID membershipId;

    @Enumerated(EnumType.STRING)
    @Column(name = "permission_key", nullable = false, length = 64)
    private HouseholdPermissionKey permissionKey;

    @Column(name = "granted", nullable = false)
    private boolean granted;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected MemberPermissionOverride() {}

    static MemberPermissionOverride create(
            UUID membershipId, HouseholdPermissionKey permissionKey, boolean granted, Instant updatedAt) {
        MemberPermissionOverride row = new MemberPermissionOverride();
        row.id = UUID.randomUUID();
        row.membershipId = membershipId;
        row.permissionKey = permissionKey;
        row.granted = granted;
        row.updatedAt = updatedAt;
        return row;
    }

    public UUID getMembershipId() {
        return membershipId;
    }

    public HouseholdPermissionKey getPermissionKey() {
        return permissionKey;
    }

    public boolean isGranted() {
        return granted;
    }

    void update(boolean granted, Instant updatedAt) {
        this.granted = granted;
        this.updatedAt = updatedAt;
    }
}