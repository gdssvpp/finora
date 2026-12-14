package com.finora.identity;

import com.finora.identity.session.InvalidCredentialsException;
import com.finora.identity.session.SessionManagementService;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordChangeService {

    private final UserAccountRepository userAccountRepository;
    private final SessionManagementService sessionManagementService;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public PasswordChangeService(
            UserAccountRepository userAccountRepository,
            SessionManagementService sessionManagementService,
            PasswordEncoder passwordEncoder,
            Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.sessionManagementService = sessionManagementService;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Transactional
    public void changePassword(UUID userId, String currentPassword, String newPassword) {
        UserAccount user = userAccountRepository.findById(userId).orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        if (!PasswordRules.isValid(newPassword)) {
            throw new IllegalArgumentException("Invalid new password");
        }
        Instant now = Instant.now(clock);
        if (!passwordEncoder.matches(newPassword, user.getPasswordHash())) {
            user.updatePasswordHash(passwordEncoder.encode(newPassword), now);
            userAccountRepository.save(user);
        }
        sessionManagementService.revokeAllSessionsForUser(userId);
    }
}