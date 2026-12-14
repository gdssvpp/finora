package com.finora.identity.session;

import com.finora.shared.api.error.ResourceNotFoundException;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionManagementService {

    private final UserSessionRepository userSessionRepository;
    private final Clock clock;

    public SessionManagementService(UserSessionRepository userSessionRepository, Clock clock) {
        this.userSessionRepository = userSessionRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<SessionSummary> listActiveSessions(UUID userId) {
        return userSessionRepository.findByUserIdAndRevokedAtIsNull(userId).stream()
                .sorted(Comparator.comparing(UserSession::getCreatedAt))
                .map(session -> new SessionSummary(
                        session.getId(),
                        session.getCreatedAt(),
                        session.getLastActivityAt(),
                        session.isActive(Instant.now(clock))))
                .toList();
    }

    @Transactional
    public void revokeSessionForUser(UUID userId, UUID sessionId) {
        UserSession session = userSessionRepository
                .findById(sessionId)
                .orElseThrow(ResourceNotFoundException::new);
        if (!session.getUserId().equals(userId)) {
            throw new AccessDeniedException("Cannot revoke another user's session");
        }
        userSessionRepository.revokeIfActive(sessionId, Instant.now(clock));
    }

    @Transactional
    public void revokeAllSessionsForUser(UUID userId) {
        Instant now = Instant.now(clock);
        for (UserSession session : userSessionRepository.findByUserIdAndRevokedAtIsNull(userId)) {
            userSessionRepository.revokeIfActive(session.getId(), now);
        }
    }

    @Transactional
    public void revokeByRefreshToken(String rawRefreshToken) {
        String hash = RefreshTokenHasher.hash(rawRefreshToken);
        UserSession session = userSessionRepository.findByRefreshTokenHash(hash).orElse(null);
        if (session != null) {
            userSessionRepository.revokeIfActive(session.getId(), Instant.now(clock));
        }
    }

    public record SessionSummary(UUID id, Instant createdAt, Instant lastActivityAt, boolean active) {}
}