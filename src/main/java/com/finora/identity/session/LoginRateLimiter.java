package com.finora.identity.session;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class LoginRateLimiter {

    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private final LoginFailureCounterRepository repository;
    private final Clock clock;

    public LoginRateLimiter(LoginFailureCounterRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public boolean isBlocked(String emailNormalized) {
        return repository
                .findById(emailNormalized)
                .map(this::isBlockedCounter)
                .orElse(false);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(String emailNormalized) {
        Instant now = Instant.now(clock);
        LoginFailureCounter counter = repository.findById(emailNormalized).orElse(null);
        if (counter == null) {
            repository.save(LoginFailureCounter.start(emailNormalized, now));
            return;
        }
        if (windowExpired(counter, now)) {
            counter.resetWindow(now);
        } else {
            counter.increment();
        }
        repository.save(counter);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void clearFailures(String emailNormalized) {
        repository.deleteById(emailNormalized);
    }

    private boolean isBlockedCounter(LoginFailureCounter counter) {
        Instant now = Instant.now(clock);
        if (windowExpired(counter, now)) {
            return false;
        }
        return counter.getFailureCount() >= MAX_FAILURES;
    }

    private boolean windowExpired(LoginFailureCounter counter, Instant now) {
        return counter.getWindowStartedAt().plus(WINDOW).isBefore(now);
    }
}