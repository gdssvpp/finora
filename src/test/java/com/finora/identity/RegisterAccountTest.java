package com.finora.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.finora.BaselineSpringBootTest;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class RegisterAccountTest {

    private static final String STRONG_PASSWORD = "Secret1!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private RegistrationService registrationService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(correlationIdFilter)
                .apply(springSecurity())
                .build();
    }

    @Test
    void successfulRegistrationPersistsHashAndOmitsSecretsFromResponse() throws Exception {
        String email = "new.user+" + java.util.UUID.randomUUID() + "@example.com";
        String body =
                """
                {"name":"  Maria  ","email":"%s","password":"%s","birthDate":"2010-05-01"}
                """
                        .formatted(email, STRONG_PASSWORD);

        Logger root = (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        root.addAppender(appender);
        try {
            MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.name").value("Maria"))
                    .andExpect(jsonPath("$.email").value(email))
                    .andExpect(jsonPath("$.birthDate").value("2010-05-01"))
                    .andReturn();

            String response = result.getResponse().getContentAsString();
            assertThat(response).doesNotContain(STRONG_PASSWORD);
            assertThat(response).doesNotContain("argon2", "bcrypt", "$");

            String normalized = EmailNormalizer.normalize(email);
            UserAccount stored = userAccountRepository.findByEmailNormalized(normalized).orElseThrow();
            assertThat(stored.getPasswordHash()).isNotEqualTo(STRONG_PASSWORD);
            assertThat(stored.getPasswordHash()).startsWith("$argon2");

            for (ILoggingEvent event : appender.list) {
                assertThat(event.getFormattedMessage()).doesNotContain(STRONG_PASSWORD);
            }
        } finally {
            root.detachAppender(appender);
        }
    }

    @Test
    void duplicateEmailReturnsGenericConflict() throws Exception {
        registerOnce("dup@example.com");
        String body =
                """
                {"name":"Other","email":"DUP@example.com","password":"%s"}
                """
                        .formatted(STRONG_PASSWORD);

        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("Conflict with current state"));

        long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM app_user WHERE email_normalized = ?", Long.class, "dup@example.com");
        assertThat(count).isEqualTo(1);
    }

    @Test
    void serviceRegistersWithoutServletLayer() {
        String email = "direct+" + java.util.UUID.randomUUID() + "@example.com";
        var response = registrationService.register(
                new com.finora.identity.web.RegisterRequest("Direct", email, STRONG_PASSWORD, null));
        assertThat(response.email()).isEqualTo(email.trim());
    }

    @Test
    void weakPasswordIsRejected() throws Exception {
        String body =
                """
                {"name":"Ana","email":"ana@example.com","password":"short1"}
                """;

        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    private void registerOnce(String email) throws Exception {
        String body =
                """
                {"name":"First","email":"%s","password":"%s"}
                """
                        .formatted(email, STRONG_PASSWORD);
        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }
}