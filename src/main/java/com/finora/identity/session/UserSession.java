package com.finora.identity.session;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_session")
public class UserSession {

    static final Duration INACTIVITY_LIMIT = Duration.ofDays(7);

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @Column(name = "user_id", nullable = false, length = 36)
    private UUID userId;

    @Column(name = "refresh_token_hash", nullable = false, length = 64)
    private String refreshTokenHash;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "last_activity_at", nullable = false)
    private Instant lastActivityAt;

    @Column(name = "absolute_expires_at", nullable = false)
    private Instant absoluteExpiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected UserSession() {}

    static UserSession open(UUID userId, String refreshTokenHash, Instant now) {
        UserSession session = new UserSession();
        session.id = UUID.randomUUID();
        session.userId = userId;
        session.refreshTokenHash = refreshTokenHash;
        session.createdAt = now;
        session.lastActivityAt = now;
        session.absoluteExpiresAt = now.plusSeconds(30L * 24 * 60 * 60);
        return session;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getRefreshTokenHash() {
        return refreshTokenHash;
    }

    public boolean isActive(Instant now) {
        return revokedAt == null && now.isBefore(absoluteExpiresAt);
    }

    public boolean canRefresh(Instant now) {
        if (!isActive(now)) {
            return false;
        }
        Instant inactivityDeadline = lastActivityAt.plus(INACTIVITY_LIMIT);
        return now.isBefore(inactivityDeadline);
    }

    public void recordRefresh(String newRefreshHash, Instant now) {
        this.refreshTokenHash = newRefreshHash;
        this.lastActivityAt = now;
    }

    public void revoke(Instant now) {
        if (revokedAt == null) {
            this.revokedAt = now;
        }
    }

    public Instant getLastActivityAt() {
        return lastActivityAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }
}