package com.finora.identity.session;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshService {

    private final UserSessionRepository userSessionRepository;
    private final ConsumedRefreshTokenRepository consumedRefreshTokenRepository;
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final AccessTokenIssuer accessTokenIssuer;
    private final Clock clock;

    public RefreshService(
            UserSessionRepository userSessionRepository,
            ConsumedRefreshTokenRepository consumedRefreshTokenRepository,
            RefreshTokenGenerator refreshTokenGenerator,
            AccessTokenIssuer accessTokenIssuer,
            Clock clock) {
        this.userSessionRepository = userSessionRepository;
        this.consumedRefreshTokenRepository = consumedRefreshTokenRepository;
        this.refreshTokenGenerator = refreshTokenGenerator;
        this.accessTokenIssuer = accessTokenIssuer;
        this.clock = clock;
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public RefreshResult refresh(String rawRefreshToken) {
        String hash = RefreshTokenHasher.hash(rawRefreshToken);
        Instant now = Instant.now(clock);

        UserSession session =
                userSessionRepository.findByRefreshTokenHashAndRevokedAtIsNull(hash).orElse(null);
        if (session != null) {
            if (!session.canRefresh(now)) {
                userSessionRepository.revokeIfActive(session.getId(), now);
                throw new InvalidRefreshTokenException();
            }
            return rotate(session, hash, now);
        }

        ConsumedRefreshToken consumed =
                consumedRefreshTokenRepository.findByTokenHash(hash).orElse(null);
        if (consumed != null) {
            UUID sessionId = consumed.getSessionId();
            userSessionRepository.findById(sessionId).ifPresent(active -> {
                if (active.getRevokedAt() == null) {
                    consumedRefreshTokenRepository.save(
                            ConsumedRefreshToken.of(active.getRefreshTokenHash(), sessionId, now));
                }
            });
            userSessionRepository.revokeIfActive(sessionId, now);
        }
        throw new InvalidRefreshTokenException();
    }

    private RefreshResult rotate(UserSession session, String previousHash, Instant now) {
        consumedRefreshTokenRepository.save(
                ConsumedRefreshToken.of(previousHash, session.getId(), now));

        String rawRefresh = refreshTokenGenerator.generate();
        session.recordRefresh(RefreshTokenHasher.hash(rawRefresh), now);
        try {
            userSessionRepository.save(session);
        } catch (OptimisticLockingFailureException ex) {
            throw new InvalidRefreshTokenException();
        }

        AccessTokenIssuer.IssuedAccessToken access = accessTokenIssuer.issueForUser(session.getUserId());
        return new RefreshResult(
                access.tokenValue(), access.expiresInSeconds(), rawRefresh, session.getId());
    }

    public record RefreshResult(String accessToken, long expiresInSeconds, String refreshToken, java.util.UUID sessionId) {}
}