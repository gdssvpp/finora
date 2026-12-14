package com.finora.identity.security;

import com.finora.identity.config.FinoraAuthProperties;
import com.finora.identity.web.RefreshTokenTransport;
import com.finora.shared.api.correlation.CorrelationIdHolder;
import com.finora.shared.api.error.ApiErrorResponse;
import com.finora.shared.api.error.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

@Component
public class FinoraCookieCsrfFilter extends OncePerRequestFilter {

    private static final Set<String> PROTECTED_PATHS = Set.of("/api/v1/auth/refresh", "/api/v1/auth/logout");

    private final FinoraAuthProperties authProperties;
    private final RefreshTokenTransport refreshTokenTransport;
    private final ObjectMapper objectMapper;

    public FinoraCookieCsrfFilter(
            FinoraAuthProperties authProperties,
            RefreshTokenTransport refreshTokenTransport,
            ObjectMapper objectMapper) {
        this.authProperties = authProperties;
        this.refreshTokenTransport = refreshTokenTransport;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (!"POST".equalsIgnoreCase(request.getMethod()) || !PROTECTED_PATHS.contains(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }
        if (refreshTokenTransport.isMobileClient(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        boolean logout = "/api/v1/auth/logout".equals(request.getRequestURI());
        boolean hasRefresh = refreshTokenTransport.readRefreshToken(request).isPresent();
        if (!hasRefresh && !logout) {
            filterChain.doFilter(request, response);
            return;
        }
        String csrfHeader = request.getHeader(authProperties.csrfHeaderName());
        String csrfCookie = readCookieValue(request, authProperties.csrfCookieName()).orElse(null);
        if (csrfHeader == null || csrfCookie == null || !csrfHeader.equals(csrfCookie)) {
            writeForbidden(response);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private static java.util.Optional<String> readCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return java.util.Optional.empty();
        }
        return Arrays.stream(cookies)
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(value -> !value.isBlank())
                .findFirst();
    }

    private void writeForbidden(HttpServletResponse response) throws IOException {
        String correlationId = CorrelationIdHolder.get();
        if (correlationId == null) {
            correlationId = "unknown";
        }
        ApiErrorResponse body = ApiErrorResponse.of(ErrorCode.FORBIDDEN, "Access denied", correlationId);
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}