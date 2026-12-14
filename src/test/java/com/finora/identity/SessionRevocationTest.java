package com.finora.identity;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import com.finora.identity.support.IdentityAuthTestSupport;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class SessionRevocationTest {

    private static final String PASSWORD = "Secret1!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    @Autowired
    private com.finora.identity.session.UserSessionRepository sessionRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(correlationIdFilter)
                .apply(springSecurity())
                .build();
    }

    @Test
    void logoutRevokesOnlyCurrentSession() throws Exception {
        String email = "logout+" + java.util.UUID.randomUUID() + "@example.com";
        IdentityAuthTestSupport.register(mockMvc, email, PASSWORD);
        var first = IdentityAuthTestSupport.loginWeb(mockMvc, email, PASSWORD);
        var second = IdentityAuthTestSupport.loginWeb(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/auth/logout")
                        .cookie(first.refreshCookie(), first.csrfCookie())
                        .header("X-Finora-Csrf", first.csrfCookie().getValue()))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(first.refreshCookie(), first.csrfCookie())
                        .header("X-Finora-Csrf", first.csrfCookie().getValue()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(second.refreshCookie(), second.csrfCookie())
                        .header("X-Finora-Csrf", second.csrfCookie().getValue()))
                .andExpect(status().isOk());
    }

    @Test
    void userRevokesAnotherOwnedSession() throws Exception {
        String email = "revoke-one+" + java.util.UUID.randomUUID() + "@example.com";
        IdentityAuthTestSupport.register(mockMvc, email, PASSWORD);
        var keep = IdentityAuthTestSupport.loginMobile(mockMvc, email, PASSWORD);
        var drop = IdentityAuthTestSupport.loginMobile(mockMvc, email, PASSWORD);

        UUID dropSessionId = sessionIdForRefresh(drop.refreshToken());

        mockMvc.perform(delete("/api/v1/users/me/sessions/" + dropSessionId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + keep.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .header("X-Finora-Client", "mobile")
                        .header("X-Finora-Refresh-Token", drop.refreshToken()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .header("X-Finora-Client", "mobile")
                        .header("X-Finora-Refresh-Token", keep.refreshToken()))
                .andExpect(status().isOk());

    }

    @Test
    void cannotRevokeAnotherUsersActiveSession() throws Exception {
        String victim = "victim+" + java.util.UUID.randomUUID() + "@example.com";
        String attacker = "attacker+" + java.util.UUID.randomUUID() + "@example.com";
        IdentityAuthTestSupport.register(mockMvc, victim, PASSWORD);
        IdentityAuthTestSupport.register(mockMvc, attacker, PASSWORD);
        var victimSession = IdentityAuthTestSupport.loginMobile(mockMvc, victim, PASSWORD);
        var attackerSession = IdentityAuthTestSupport.loginMobile(mockMvc, attacker, PASSWORD);
        UUID victimSessionId = sessionIdForRefresh(victimSession.refreshToken());

        mockMvc.perform(delete("/api/v1/users/me/sessions/" + victimSessionId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + attackerSession.accessToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .header("X-Finora-Client", "mobile")
                        .header("X-Finora-Refresh-Token", victimSession.refreshToken()))
                .andExpect(status().isOk());
    }

    private UUID sessionIdForRefresh(String rawRefresh) {
        String hash = com.finora.identity.session.RefreshTokenHasher.hash(rawRefresh);
        return sessionRepository.findByRefreshTokenHash(hash).orElseThrow().getId();
    }

    @Test
    void revokeAllEndsEverySession() throws Exception {
        String email = "revoke-all+" + java.util.UUID.randomUUID() + "@example.com";
        IdentityAuthTestSupport.register(mockMvc, email, PASSWORD);
        var first = IdentityAuthTestSupport.loginMobile(mockMvc, email, PASSWORD);
        IdentityAuthTestSupport.loginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(delete("/api/v1/users/me/sessions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + first.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .header("X-Finora-Client", "mobile")
                        .header("X-Finora-Refresh-Token", first.refreshToken())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}