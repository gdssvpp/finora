package com.finora.identity.session;

import com.finora.identity.EmailNormalizer;
import com.finora.identity.config.LoginTimingConstants;
import com.finora.identity.UserAccount;
import com.finora.identity.UserAccountRepository;
import java.time.Instant;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginService {

    private final UserAccountRepository userAccountRepository;
    private final UserSessionRepository userSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoginRateLimiter loginRateLimiter;
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final AccessTokenIssuer accessTokenIssuer;
    private final java.time.Clock clock;
    private final LoginTimingConstants loginTimingConstants;

    public LoginService(
            UserAccountRepository userAccountRepository,
            UserSessionRepository userSessionRepository,
            PasswordEncoder passwordEncoder,
            LoginRateLimiter loginRateLimiter,
            RefreshTokenGenerator refreshTokenGenerator,
            AccessTokenIssuer accessTokenIssuer,
            java.time.Clock clock,
            LoginTimingConstants loginTimingConstants) {
        this.userAccountRepository = userAccountRepository;
        this.userSessionRepository = userSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.loginRateLimiter = loginRateLimiter;
        this.refreshTokenGenerator = refreshTokenGenerator;
        this.accessTokenIssuer = accessTokenIssuer;
        this.clock = clock;
        this.loginTimingConstants = loginTimingConstants;
    }

    @Transactional
    public LoginResult login(String email, String password) {
        String normalizedEmail = EmailNormalizer.normalize(email);
        if (loginRateLimiter.isBlocked(normalizedEmail)) {
            throw new InvalidCredentialsException();
        }

        UserAccount user = userAccountRepository
                .findByEmailNormalized(normalizedEmail)
                .orElse(null);
        boolean passwordMatches = user == null
                ? passwordEncoder.matches(password, loginTimingConstants.dummyPasswordHash())
                : passwordEncoder.matches(password, user.getPasswordHash());
        if (user == null || !passwordMatches) {
            loginRateLimiter.recordFailure(normalizedEmail);
            throw new InvalidCredentialsException();
        }

        loginRateLimiter.clearFailures(normalizedEmail);

        String rawRefresh = refreshTokenGenerator.generate();
        Instant now = Instant.now(clock);
        UserSession session =
                UserSession.open(user.getId(), RefreshTokenHasher.hash(rawRefresh), now);
        userSessionRepository.save(session);

        AccessTokenIssuer.IssuedAccessToken access = accessTokenIssuer.issueForUser(user.getId());
        return new LoginResult(access.tokenValue(), access.expiresInSeconds(), rawRefresh, session.getId());
    }

    public record LoginResult(String accessToken, long expiresInSeconds, String refreshToken, java.util.UUID sessionId) {}
}