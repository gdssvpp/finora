package com.finora.household;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "invitation_redemption_failure")
public class InvitationRedemptionFailure {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @Column(name = "user_id", nullable = false, length = 36)
    private UUID userId;

    @Column(name = "attempted_at", nullable = false)
    private Instant attemptedAt;

    protected InvitationRedemptionFailure() {}

    static InvitationRedemptionFailure record(UUID userId, Instant attemptedAt) {
        InvitationRedemptionFailure row = new InvitationRedemptionFailure();
        row.id = UUID.randomUUID();
        row.userId = userId;
        row.attemptedAt = attemptedAt;
        return row;
    }
}