package com.finora.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import com.finora.identity.session.UserSessionRepository;
import com.finora.identity.support.IdentityAuthTestSupport;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class ChangePasswordTest {

    private static final String OLD_PASSWORD = "Secret1!";
    private static final String NEW_PASSWORD = "Fresh2@x";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    @Autowired
    private UserSessionRepository userSessionRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(correlationIdFilter)
                .apply(springSecurity())
                .build();
    }

    @Test
    void changePasswordRevokesSessionsAndRequiresNewLogin() throws Exception {
        String email = "pwd-change+" + java.util.UUID.randomUUID() + "@example.com";
        var first = IdentityAuthTestSupport.registerAndLoginWeb(mockMvc, email, OLD_PASSWORD);
        IdentityAuthTestSupport.loginWeb(mockMvc, email, OLD_PASSWORD);
        var user = userAccountRepository.findByEmailNormalized(EmailNormalizer.normalize(email)).orElseThrow();
        assertThat(userSessionRepository.findByUserIdAndRevokedAtIsNull(user.getId())).hasSize(2);

        mockMvc.perform(post("/api/v1/users/me/password")
                        .header("Authorization", "Bearer " + first.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"currentPassword":"%s","newPassword":"%s"}
                                """
                                        .formatted(OLD_PASSWORD, NEW_PASSWORD)))
                .andExpect(status().isNoContent());

        assertThat(userSessionRepository.findByUserIdAndRevokedAtIsNull(user.getId())).isEmpty();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"email":"%s","password":"%s"}
                                """
                                        .formatted(email, OLD_PASSWORD)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"email":"%s","password":"%s"}
                                """
                                        .formatted(email, NEW_PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void wrongCurrentPasswordLeavesHashAndSessions() throws Exception {
        String email = "pwd-wrong+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginWeb(mockMvc, email, OLD_PASSWORD);
        var user = userAccountRepository.findByEmailNormalized(EmailNormalizer.normalize(email)).orElseThrow();

        mockMvc.perform(post("/api/v1/users/me/password")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"currentPassword":"Wrong9!!","newPassword":"%s"}
                                """
                                        .formatted(NEW_PASSWORD)))
                .andExpect(status().isUnauthorized());

        assertThat(userSessionRepository.findByUserIdAndRevokedAtIsNull(user.getId())).hasSize(1);
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"email":"%s","password":"%s"}
                                """
                                        .formatted(email, OLD_PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void samePasswordRevokesSessionsAndStillLogsIn() throws Exception {
        String email = "pwd-same+" + java.util.UUID.randomUUID() + "@example.com";
        var first = IdentityAuthTestSupport.registerAndLoginWeb(mockMvc, email, OLD_PASSWORD);
        IdentityAuthTestSupport.loginWeb(mockMvc, email, OLD_PASSWORD);
        var user = userAccountRepository.findByEmailNormalized(EmailNormalizer.normalize(email)).orElseThrow();
        assertThat(userSessionRepository.findByUserIdAndRevokedAtIsNull(user.getId())).hasSize(2);

        mockMvc.perform(post("/api/v1/users/me/password")
                        .header("Authorization", "Bearer " + first.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"currentPassword":"%s","newPassword":"%s"}
                                """
                                        .formatted(OLD_PASSWORD, OLD_PASSWORD)))
                .andExpect(status().isNoContent());

        assertThat(userSessionRepository.findByUserIdAndRevokedAtIsNull(user.getId())).isEmpty();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"email":"%s","password":"%s"}
                                """
                                        .formatted(email, OLD_PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void weakNewPasswordIsRejected() throws Exception {
        String email = "pwd-weak+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginWeb(mockMvc, email, OLD_PASSWORD);

        mockMvc.perform(post("/api/v1/users/me/password")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"currentPassword":"%s","newPassword":"short1"}
                                """
                                        .formatted(OLD_PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

}