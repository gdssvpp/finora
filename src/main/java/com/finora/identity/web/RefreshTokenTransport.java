package com.finora.identity.web;

import com.finora.identity.config.FinoraAuthProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenTransport {

    private final FinoraAuthProperties authProperties;

    public RefreshTokenTransport(FinoraAuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    public boolean isMobileClient(HttpServletRequest request) {
        String headerValue = request.getHeader(authProperties.mobileClientHeader());
        return headerValue != null && authProperties.mobileClientValue().equalsIgnoreCase(headerValue.trim());
    }

    public Optional<String> readRefreshToken(HttpServletRequest request) {
        if (isMobileClient(request)) {
            String header = request.getHeader(authProperties.mobileRefreshHeader());
            if (header == null || header.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(header.trim());
        }
        return readCookie(request, authProperties.refreshCookieName());
    }

    private static Optional<String> readCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        return Arrays.stream(cookies)
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(value -> !value.isBlank())
                .findFirst();
    }
}