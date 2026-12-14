package com.finora.identity;

import com.finora.identity.web.RegisterRequest;
import com.finora.identity.web.RegisterResponse;
import com.finora.shared.api.error.ConflictException;
import com.finora.shared.persistence.DataIntegrityViolations;
import java.time.Clock;
import java.time.Instant;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public RegistrationService(
            UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder, Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String trimmedName = request.name().trim();
        String trimmedEmail = request.email().trim();
        String normalizedEmail = EmailNormalizer.normalize(trimmedEmail);

        if (userAccountRepository.existsByEmailNormalized(normalizedEmail)) {
            throw new ConflictException();
        }

        Instant now = Instant.now(clock);
        String passwordHash = passwordEncoder.encode(request.password());
        UserAccount user = UserAccount.createNew(
                trimmedName, trimmedEmail, normalizedEmail, passwordHash, request.birthDate(), now);
        try {
            userAccountRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            if (DataIntegrityViolations.isAppUserEmailNormalizedUniqueViolation(ex)) {
                throw new ConflictException();
            }
            throw ex;
        }

        return new RegisterResponse(
                user.getId().toString(), user.getName(), user.getEmail(), user.getBirthDate());
    }
}