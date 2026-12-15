package com.finora.notification;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import com.finora.identity.EmailNormalizer;
import com.finora.identity.UserAccountRepository;
import com.finora.identity.support.IdentityAuthTestSupport;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class NotificationInboxTest {

    private static final String PASSWORD = "Secret1!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private AppNotificationRepository appNotificationRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(correlationIdFilter)
                .apply(springSecurity())
                .build();
    }

    @Test
    void emptyInboxReturnsEmptyPage() throws Exception {
        String email = "empty-inbox+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void listMarkReadAndForeignAccessDenied() throws Exception {
        String ownerEmail = "notify-owner+" + java.util.UUID.randomUUID() + "@example.com";
        String otherEmail = "notify-other+" + java.util.UUID.randomUUID() + "@example.com";
        var ownerSession = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var otherSession = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, otherEmail, PASSWORD);

        var ownerId = userAccountRepository
                .findByEmailNormalized(EmailNormalizer.normalize(ownerEmail))
                .orElseThrow()
                .getId();

        AppNotification saved = appNotificationRepository.save(AppNotification.create(
                ownerId,
                null,
                NotificationCategory.SECURITY,
                "Session",
                "New login detected",
                Instant.parse("2026-01-01T12:00:00Z")));

        mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + ownerSession.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].category").value("SECURITY"))
                .andExpect(jsonPath("$.items[0].read").value(false));

        mockMvc.perform(post("/api/v1/notifications/" + saved.getId() + "/read")
                        .header("Authorization", "Bearer " + ownerSession.accessToken()))
                .andExpect(status().isNoContent());

        Instant readAt = jdbcTemplate.queryForObject(
                "SELECT read_at FROM app_notification WHERE id = ?", Instant.class, saved.getId().toString());
        org.assertj.core.api.Assertions.assertThat(readAt).isNotNull();

        mockMvc.perform(post("/api/v1/notifications/" + saved.getId() + "/read")
                        .header("Authorization", "Bearer " + ownerSession.accessToken()))
                .andExpect(status().isNoContent());

        long rowCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM app_notification WHERE id = ?", Long.class, saved.getId().toString());
        org.assertj.core.api.Assertions.assertThat(rowCount).isEqualTo(1);

        mockMvc.perform(post("/api/v1/notifications/" + saved.getId() + "/read")
                        .header("Authorization", "Bearer " + otherSession.accessToken()))
                .andExpect(status().isForbidden());
    }
}