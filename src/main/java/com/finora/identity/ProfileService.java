package com.finora.identity;

import com.finora.identity.web.ProfileResponse;
import com.finora.identity.web.UpdateProfileRequest;
import com.finora.shared.api.error.ConflictException;
import com.finora.shared.api.error.ResourceNotFoundException;
import com.finora.shared.persistence.DataIntegrityViolations;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final UserAccountRepository userAccountRepository;
    private final Clock clock;

    public ProfileService(UserAccountRepository userAccountRepository, Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getCurrentProfile(UUID userId) {
        UserAccount user = userAccountRepository.findById(userId).orElseThrow(ResourceNotFoundException::new);
        return toResponse(user);
    }

    @Transactional
    public ProfileResponse updateCurrentProfile(UUID userId, UpdateProfileRequest request) {
        UserAccount user = userAccountRepository.findById(userId).orElseThrow(ResourceNotFoundException::new);
        LocalDate birthDate = request.birthDateSpecified() ? request.birthDate() : user.getBirthDate();
        if (!BirthDateRules.isValid(birthDate, clock)) {
            throw new IllegalArgumentException("Invalid birth date");
        }

        String trimmedEmail = request.email();
        String normalized = EmailNormalizer.normalize(trimmedEmail);
        if (!normalized.equals(user.getEmailNormalized())
                && userAccountRepository.existsByEmailNormalized(normalized)) {
            throw new ConflictException();
        }

        user.updateProfile(request.name(), trimmedEmail, normalized, birthDate, Instant.now(clock));
        try {
            userAccountRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            if (DataIntegrityViolations.isAppUserEmailNormalizedUniqueViolation(ex)) {
                throw new ConflictException();
            }
            throw ex;
        }
        return toResponse(user);
    }

    private static ProfileResponse toResponse(UserAccount user) {
        return new ProfileResponse(
                user.getId().toString(), user.getName(), user.getEmail(), user.getBirthDate());
    }
}