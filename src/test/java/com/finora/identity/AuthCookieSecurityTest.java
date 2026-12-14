package com.finora.identity;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import com.finora.identity.support.IdentityAuthTestSupport;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class AuthCookieSecurityTest {

    private static final String PASSWORD = "Secret1!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(correlationIdFilter)
                .apply(springSecurity())
                .build();
    }

    @Test
    void csrfCookieUsesRootPath() throws Exception {
        String email = "csrf-path+" + java.util.UUID.randomUUID() + "@example.com";
        IdentityAuthTestSupport.register(mockMvc, email, PASSWORD);
        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                                        "/api/v1/auth/login")
                                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {"email":"%s","password":"%s"}
                                        """
                                                .formatted(email, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(cookie().path("finora_csrf", "/"));
    }

    @Test
    void cookieRefreshWithoutCsrfHeaderIsForbidden() throws Exception {
        String email = "csrf-miss+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginWeb(mockMvc, email, PASSWORD);
        mockMvc.perform(post("/api/v1/auth/refresh").cookie(session.refreshCookie(), session.csrfCookie()))
                .andExpect(status().isForbidden());
    }

    @Test
    void cookieLogoutWithoutCsrfHeaderIsForbidden() throws Exception {
        String email = "logout-csrf+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginWeb(mockMvc, email, PASSWORD);
        mockMvc.perform(post("/api/v1/auth/logout").cookie(session.refreshCookie(), session.csrfCookie()))
                .andExpect(status().isForbidden());
    }

    @Test
    void logoutWithoutRefreshCookieDoesNotClearSession() throws Exception {
        String email = "logout-empty+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginWeb(mockMvc, email, PASSWORD);
        mockMvc.perform(post("/api/v1/auth/logout")
                        .cookie(session.csrfCookie())
                        .header("X-Finora-Csrf", session.csrfCookie().getValue()))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(session.refreshCookie(), session.csrfCookie())
                        .header("X-Finora-Csrf", session.csrfCookie().getValue()))
                .andExpect(status().isOk());
    }
}