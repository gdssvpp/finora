package com.finora.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "finora.auth")
public record FinoraAuthProperties(
        String refreshCookieName,
        boolean refreshCookieSecure,
        String mobileClientHeader,
        String mobileClientValue,
        String mobileRefreshHeader,
        String csrfCookieName,
        String csrfHeaderName) {}