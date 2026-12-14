package com.finora.household;

import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvitationRedemptionFailureRepository extends JpaRepository<InvitationRedemptionFailure, UUID> {

    @Query(
            """
            select count(f) from InvitationRedemptionFailure f
            where f.userId = :userId and f.attemptedAt >= :since
            """)
    long countFailuresSince(@Param("userId") UUID userId, @Param("since") Instant since);
}