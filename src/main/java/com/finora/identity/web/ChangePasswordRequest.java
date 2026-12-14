package com.finora.identity.web;

import com.finora.identity.validation.ValidRegistrationPassword;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = false)
public record ChangePasswordRequest(
        @NotBlank String currentPassword, @NotBlank @ValidRegistrationPassword String newPassword) {}