package com.finora.identity.validation;

import com.finora.identity.BirthDateRules;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.Clock;
import java.time.LocalDate;

public class RegistrationBirthDateValidator implements ConstraintValidator<ValidRegistrationBirthDate, LocalDate> {

    private final Clock clock;

    public RegistrationBirthDateValidator() {
        this(Clock.systemUTC());
    }

    RegistrationBirthDateValidator(Clock clock) {
        this.clock = clock;
    }

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        return BirthDateRules.isValid(value, clock);
    }
}