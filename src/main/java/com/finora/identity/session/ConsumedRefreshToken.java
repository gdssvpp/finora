package com.finora.identity.session;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "consumed_refresh_token")
public class ConsumedRefreshToken {

    @Id
    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    @Column(name = "session_id", nullable = false, length = 36)
    private UUID sessionId;

    @Column(name = "consumed_at", nullable = false)
    private Instant consumedAt;

    protected ConsumedRefreshToken() {}

    static ConsumedRefreshToken of(String tokenHash, UUID sessionId, Instant consumedAt) {
        ConsumedRefreshToken row = new ConsumedRefreshToken();
        row.tokenHash = tokenHash;
        row.sessionId = sessionId;
        row.consumedAt = consumedAt;
        return row;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public UUID getSessionId() {
        return sessionId;
    }
}