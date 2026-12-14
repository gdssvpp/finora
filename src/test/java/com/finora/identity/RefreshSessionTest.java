package com.finora.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import com.finora.identity.session.UserSessionRepository;
import com.finora.identity.support.IdentityAuthTestSupport;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class RefreshSessionTest {

    private static final String PASSWORD = "Secret1!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    @Autowired
    private UserSessionRepository userSessionRepository;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(correlationIdFilter)
                .apply(springSecurity())
                .build();
    }

    @Test
    void webRefreshRotatesTokenAndUpdatesActivity() throws Exception {
        String email = "refresh+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginWeb(mockMvc, email, PASSWORD);
        String firstRefresh = session.refreshCookie().getValue();

        MvcResult refreshed = mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(session.refreshCookie(), session.csrfCookie())
                        .header("X-Finora-Csrf", session.csrfCookie().getValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresInSeconds").value(900))
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andExpect(cookie().exists("finora_refresh"))
                .andReturn();

        String secondRefresh = refreshed.getResponse().getCookie("finora_refresh").getValue();
        assertThat(secondRefresh).isNotEqualTo(firstRefresh);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(new jakarta.servlet.http.Cookie("finora_refresh", firstRefresh), session.csrfCookie())
                        .header("X-Finora-Csrf", session.csrfCookie().getValue()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void reuseRevokesSessionWithoutAffectingOtherSessions() throws Exception {
        String email = "reuse+" + java.util.UUID.randomUUID() + "@example.com";
        IdentityAuthTestSupport.register(mockMvc, email, PASSWORD);
        var first = IdentityAuthTestSupport.loginWeb(mockMvc, email, PASSWORD);
        var second = IdentityAuthTestSupport.loginWeb(mockMvc, email, PASSWORD);
        String staleRefresh = first.refreshCookie().getValue();

        MvcResult rotated = mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(first.refreshCookie(), first.csrfCookie())
                        .header("X-Finora-Csrf", first.csrfCookie().getValue()))
                .andExpect(status().isOk())
                .andReturn();
        String rotatedRefresh = rotated.getResponse().getCookie("finora_refresh").getValue();

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(new jakarta.servlet.http.Cookie("finora_refresh", staleRefresh), first.csrfCookie())
                        .header("X-Finora-Csrf", first.csrfCookie().getValue()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(
                                new jakarta.servlet.http.Cookie("finora_refresh", rotatedRefresh),
                                first.csrfCookie())
                        .header("X-Finora-Csrf", first.csrfCookie().getValue()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(second.refreshCookie(), second.csrfCookie())
                        .header("X-Finora-Csrf", second.csrfCookie().getValue()))
                .andExpect(status().isOk());
    }

    @Test
    @Transactional
    void expiredAbsoluteLifetimeRejectsRefresh() throws Exception {
        String email = "absolute+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginWeb(mockMvc, email, PASSWORD);
        var user = entityManager
                .createQuery("select u from UserAccount u where u.emailNormalized = :email", UserAccount.class)
                .setParameter("email", EmailNormalizer.normalize(email))
                .getSingleResult();
        var stored = userSessionRepository.findByUserId(user.getId()).getFirst();
        entityManager
                .createQuery("update UserSession s set s.absoluteExpiresAt = :expired where s.id = :id")
                .setParameter("expired", Instant.now().minus(1, ChronoUnit.DAYS))
                .setParameter("id", stored.getId())
                .executeUpdate();
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(session.refreshCookie(), session.csrfCookie())
                        .header("X-Finora-Csrf", session.csrfCookie().getValue()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    void inactivityAtExactlySevenDaysRejectsRefresh() throws Exception {
        String email = "seven-days+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginWeb(mockMvc, email, PASSWORD);
        var user = entityManager
                .createQuery("select u from UserAccount u where u.emailNormalized = :email", UserAccount.class)
                .setParameter("email", EmailNormalizer.normalize(email))
                .getSingleResult();
        var stored = userSessionRepository.findByUserId(user.getId()).getFirst();
        entityManager
                .createQuery("update UserSession s set s.lastActivityAt = :stale where s.id = :id")
                .setParameter("stale", Instant.now().minus(7, ChronoUnit.DAYS))
                .setParameter("id", stored.getId())
                .executeUpdate();
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(session.refreshCookie(), session.csrfCookie())
                        .header("X-Finora-Csrf", session.csrfCookie().getValue()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    void expiredInactivityRejectsRefresh() throws Exception {
        String email = "inactive+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginWeb(mockMvc, email, PASSWORD);
        var user = entityManager
                .createQuery("select u from UserAccount u where u.emailNormalized = :email", UserAccount.class)
                .setParameter("email", EmailNormalizer.normalize(email))
                .getSingleResult();
        var stored = userSessionRepository.findByUserId(user.getId()).getFirst();
        entityManager
                .createQuery(
                        "update UserSession s set s.lastActivityAt = :stale where s.id = :id")
                .setParameter("stale", Instant.now().minus(8, ChronoUnit.DAYS))
                .setParameter("id", stored.getId())
                .executeUpdate();
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(session.refreshCookie(), session.csrfCookie())
                        .header("X-Finora-Csrf", session.csrfCookie().getValue()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mobileRefreshUsesHeaderWithoutCsrf() throws Exception {
        String email = "mob-ref+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .header("X-Finora-Client", "mobile")
                        .header("X-Finora-Refresh-Token", session.refreshToken())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }
}