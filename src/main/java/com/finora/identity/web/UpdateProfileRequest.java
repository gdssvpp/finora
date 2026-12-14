package com.finora.identity.web;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public final class UpdateProfileRequest {

    @NotBlank
    @Size(min = 1, max = 120)
    private String name;

    @NotBlank
    @Email
    private String email;

    private LocalDate birthDate;
    private boolean birthDateSpecified;

    public String name() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public String email() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
    }

    public LocalDate birthDate() {
        return birthDate;
    }

    public boolean birthDateSpecified() {
        return birthDateSpecified;
    }

    @JsonProperty("birthDate")
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
        this.birthDateSpecified = true;
    }

}