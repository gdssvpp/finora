package com.finora.household;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "household_invitation")
public class HouseholdInvitation {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @Column(name = "household_id", nullable = false, length = 36)
    private UUID householdId;

    @Column(name = "code_hash", nullable = false, length = 64, unique = true)
    private String codeHash;

    @Column(name = "created_by", nullable = false, length = 36)
    private UUID createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    protected HouseholdInvitation() {}

    static HouseholdInvitation create(
            UUID householdId, String codeHash, UUID createdBy, Instant createdAt, Instant expiresAt) {
        HouseholdInvitation invitation = new HouseholdInvitation();
        invitation.id = UUID.randomUUID();
        invitation.householdId = householdId;
        invitation.codeHash = codeHash;
        invitation.createdBy = createdBy;
        invitation.createdAt = createdAt;
        invitation.expiresAt = expiresAt;
        return invitation;
    }

    public UUID getHouseholdId() {
        return householdId;
    }

    public String getCodeHash() {
        return codeHash;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    boolean isValidAt(Instant now) {
        return cancelledAt == null && !expiresAt.isBefore(now);
    }

    void cancel(Instant when) {
        this.cancelledAt = when;
    }
}