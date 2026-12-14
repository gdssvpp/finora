package com.finora.identity.web;

import com.finora.identity.config.FinoraAuthProperties;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class AuthCookies {

    private final FinoraAuthProperties authProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthCookies(FinoraAuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    public void attachWebSessionCookies(String rawRefreshToken, jakarta.servlet.http.HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie(rawRefreshToken).toString());
        response.addHeader(HttpHeaders.SET_COOKIE, csrfCookie(newCsrfToken()).toString());
    }

    public void rotateWebRefreshCookie(String rawRefreshToken, jakarta.servlet.http.HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie(rawRefreshToken).toString());
    }

    public void clearWebSessionCookies(jakarta.servlet.http.HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, clearCookie(authProperties.refreshCookieName(), true).toString());
        response.addHeader(HttpHeaders.SET_COOKIE, clearCookie(authProperties.csrfCookieName(), false).toString());
    }

    public String newCsrfToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private ResponseCookie refreshCookie(String rawRefreshToken) {
        return ResponseCookie.from(authProperties.refreshCookieName(), rawRefreshToken)
                .httpOnly(true)
                .secure(authProperties.refreshCookieSecure())
                .sameSite("Strict")
                .path("/api/v1/auth")
                .maxAge(Duration.ofDays(30))
                .build();
    }

    private ResponseCookie csrfCookie(String token) {
        return ResponseCookie.from(authProperties.csrfCookieName(), token)
                .httpOnly(false)
                .secure(authProperties.refreshCookieSecure())
                .sameSite("Strict")
                .path("/")
                .maxAge(Duration.ofDays(30))
                .build();
    }

    private ResponseCookie clearCookie(String name, boolean httpOnly) {
        String path = authProperties.csrfCookieName().equals(name) ? "/" : "/api/v1/auth";
        return ResponseCookie.from(name, "")
                .httpOnly(httpOnly)
                .secure(authProperties.refreshCookieSecure())
                .sameSite("Strict")
                .path(path)
                .maxAge(0)
                .build();
    }
}