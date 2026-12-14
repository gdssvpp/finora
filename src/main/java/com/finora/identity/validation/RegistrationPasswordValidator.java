package com.finora.identity.validation;

import com.finora.identity.PasswordRules;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RegistrationPasswordValidator implements ConstraintValidator<ValidRegistrationPassword, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return PasswordRules.isValid(value);
    }
}