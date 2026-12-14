package com.finora.identity.session;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

public interface UserSessionRepository extends CrudRepository<UserSession, UUID> {

    List<UserSession> findByUserId(UUID userId);

    List<UserSession> findByUserIdAndRevokedAtIsNull(UUID userId);

    java.util.Optional<UserSession> findByRefreshTokenHash(String refreshTokenHash);

    java.util.Optional<UserSession> findByRefreshTokenHashAndRevokedAtIsNull(String refreshTokenHash);

    long countByUserIdAndRevokedAtIsNull(UUID userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            "UPDATE VERSIONED UserSession s SET s.revokedAt = :revokedAt WHERE s.id = :id AND s.revokedAt IS NULL")
    int revokeIfActive(@Param("id") UUID id, @Param("revokedAt") Instant revokedAt);
}