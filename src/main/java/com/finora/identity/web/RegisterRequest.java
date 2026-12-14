package com.finora.identity.web;

import com.finora.identity.validation.ValidRegistrationBirthDate;
import com.finora.identity.validation.ValidRegistrationPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record RegisterRequest(
        @NotBlank @Size(min = 1, max = 120) String name,
        @NotBlank @Email String email,
        @NotBlank @ValidRegistrationPassword String password,
        @ValidRegistrationBirthDate LocalDate birthDate) {

    public RegisterRequest {
        name = name.trim();
        email = email.trim();
    }
}