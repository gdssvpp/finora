package com.finora.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import com.finora.identity.session.RefreshTokenHasher;
import com.finora.identity.session.UserSessionRepository;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class LoginSessionTest {

    private static final String PASSWORD = "Secret1!";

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
    void loginCreatesSessionAndReturnsAccessTokenWithoutRefreshInBodyForWeb() throws Exception {
        String email = "login+" + java.util.UUID.randomUUID() + "@example.com";
        register(email);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresInSeconds").value(900))
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andExpect(cookie().exists("finora_refresh"))
                .andExpect(cookie().httpOnly("finora_refresh", true))
                .andExpect(cookie().path("finora_refresh", "/api/v1/auth"))
                .andExpect(cookie().path("finora_csrf", "/"))
                .andReturn();

        String body = result.getResponse().getContentAsString();
        assertThat(body).doesNotContain(PASSWORD);

        var refreshCookie = result.getResponse().getCookie("finora_refresh");
        var user = userAccountRepository.findByEmailNormalized(EmailNormalizer.normalize(email)).orElseThrow();
        var sessions = userSessionRepository.findByUserId(user.getId());
        assertThat(sessions).hasSize(1);
        assertThat(sessions.getFirst().getRefreshTokenHash())
                .isEqualTo(RefreshTokenHasher.hash(refreshCookie.getValue()));
    }

    @Test
    void secondLoginKeepsFirstSessionActive() throws Exception {
        String email = "multi+" + java.util.UUID.randomUUID() + "@example.com";
        register(email);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, PASSWORD)))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, PASSWORD)))
                .andExpect(status().isOk());

        var user = userAccountRepository.findByEmailNormalized(EmailNormalizer.normalize(email)).orElseThrow();
        assertThat(userSessionRepository.findByUserId(user.getId())).hasSize(2);
    }

    @Test
    void invalidCredentialsAreGeneric() throws Exception {
        String email = "missing@example.com";
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    void rateLimitsRepeatedFailures() throws Exception {
        String email = "rate+" + java.util.UUID.randomUUID() + "@example.com";
        register(email);
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginBody(email, "Wrong9!!")))
                    .andExpect(status().isUnauthorized());
        }
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mobileClientReceivesRefreshTokenInBody() throws Exception {
        String email = "mobile+" + java.util.UUID.randomUUID() + "@example.com";
        register(email);

        mockMvc.perform(post("/api/v1/auth/login")
                        .header("X-Finora-Client", "mobile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    private void register(String email) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"User","email":"%s","password":"%s"}
                                """
                                        .formatted(email, PASSWORD)))
                .andExpect(status().isCreated());
    }

    private static String loginBody(String email, String password) {
        return """
                {"email":"%s","password":"%s"}
                """
                .formatted(email, password);
    }
}