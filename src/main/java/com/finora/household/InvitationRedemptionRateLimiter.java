package com.finora.household;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InvitationRedemptionRateLimiter {

    private final InvitationRedemptionFailureRepository redemptionFailureRepository;
    private final Clock clock;

    public InvitationRedemptionRateLimiter(
            InvitationRedemptionFailureRepository redemptionFailureRepository, Clock clock) {
        this.redemptionFailureRepository = redemptionFailureRepository;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public boolean isBlocked(UUID userId) {
        Instant since = Instant.now(clock).minus(HouseholdInvitationService.FAILURE_WINDOW_MINUTES, ChronoUnit.MINUTES);
        return redemptionFailureRepository.countFailuresSince(userId, since)
                >= HouseholdInvitationService.MAX_FAILED_REDEMPTIONS;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(UUID userId) {
        redemptionFailureRepository.save(
                InvitationRedemptionFailure.record(userId, Instant.now(clock)));
    }
}