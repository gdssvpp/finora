package com.finora.identity.config;

import org.springframework.stereotype.Component;

@Component
public class LoginTimingConstants {

    private final String dummyPasswordHash;

    LoginTimingConstants(org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        this.dummyPasswordHash = passwordEncoder.encode("Finora-Login-Timing-Dummy-Not-A-Real-Password-1!");
    }

    public String dummyPasswordHash() {
        return dummyPasswordHash;
    }
}