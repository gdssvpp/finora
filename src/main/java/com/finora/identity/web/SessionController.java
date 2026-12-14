package com.finora.identity.web;

import com.finora.identity.session.SessionManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/users/me/sessions", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Sessions")
public class SessionController {

    private final SessionManagementService sessionManagementService;

    public SessionController(SessionManagementService sessionManagementService) {
        this.sessionManagementService = sessionManagementService;
    }

    @GetMapping
    @Operation(summary = "List active sessions for the current user")
    public List<SessionResponse> listSessions(@AuthenticationPrincipal Jwt jwt) {
        return sessionManagementService.listActiveSessions(userId(jwt)).stream()
                .map(row -> new SessionResponse(row.id(), row.createdAt(), row.lastActivityAt(), row.active()))
                .toList();
    }

    @DeleteMapping("/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Revoke one of the current user's sessions")
    public void revokeSession(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID sessionId) {
        sessionManagementService.revokeSessionForUser(userId(jwt), sessionId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Revoke all sessions for the current user")
    public void revokeAll(@AuthenticationPrincipal Jwt jwt) {
        sessionManagementService.revokeAllSessionsForUser(userId(jwt));
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    public record SessionResponse(UUID id, java.time.Instant createdAt, java.time.Instant lastActivityAt, boolean active) {}
}