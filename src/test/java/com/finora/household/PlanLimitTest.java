package com.finora.household;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import com.finora.identity.EmailNormalizer;
import com.finora.identity.UserAccountRepository;
import com.finora.identity.UserPlan;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.finora.identity.support.IdentityAuthTestSupport;
import com.finora.shared.api.error.ConflictException;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class PlanLimitTest {

    private static final String PASSWORD = "Secret1!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private HouseholdRepository householdRepository;

    @Autowired
    private HouseholdMembershipRepository householdMembershipRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlanLimitService planLimitService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(correlationIdFilter)
                .apply(springSecurity())
                .build();
    }

    @Test
    void archivedHouseholdDoesNotCountTowardOwnedLimit() throws Exception {
        String email = "arch-count+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);
        var user = userAccountRepository.findByEmailNormalized(EmailNormalizer.normalize(email)).orElseThrow();

        Instant now = Instant.now();
        Household archived = householdRepository.save(Household.createActive(user.getId(), "Archived One", now));
        archived.rename("Archived One", now);
        householdMembershipRepository.save(HouseholdMembership.createOwner(archived, user.getId(), now));
        jdbcTemplate.update("UPDATE household SET status = 'ARCHIVED', archived_at = ? WHERE id = ?", now, archived.getId());

        mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Active After Archive\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void joinRejectedWhenTotalBucketFull() throws Exception {
        String email = "join-cap+" + java.util.UUID.randomUUID() + "@example.com";
        IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);
        var user = userAccountRepository.findByEmailNormalized(EmailNormalizer.normalize(email)).orElseThrow();
        Instant now = Instant.now();
        Household owned = householdRepository.save(Household.createActive(user.getId(), "Owned", now));
        householdMembershipRepository.save(HouseholdMembership.createOwner(owned, user.getId(), now));
        UUID otherUserId = java.util.UUID.randomUUID();
        jdbcTemplate.update(
                """
                INSERT INTO app_user (id, name, email, email_normalized, password_hash, plan_code, created_at, updated_at)
                VALUES (?, 'Other', 'other@example.com', 'other@example.com', 'hash', 'FREE', ?, ?)
                """,
                otherUserId.toString(),
                now,
                now);
        Household otherOwner = householdRepository.save(Household.createActive(otherUserId, "Other", now));
        householdMembershipRepository.save(HouseholdMembership.createOwner(otherOwner, otherUserId, now));
        householdMembershipRepository.save(HouseholdMembership.createMember(otherOwner, user.getId(), now));

        assertThrows(ConflictException.class, () -> planLimitService.assertCanJoinHousehold(user.getId()));
        assertThrows(ConflictException.class, () -> planLimitService.assertCanCreateOwnedHousehold(user.getId()));
    }

    @Test
    void joinAllowedWithFreeSlot() throws Exception {
        String email = "join-ok+" + java.util.UUID.randomUUID() + "@example.com";
        IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);
        var user = userAccountRepository.findByEmailNormalized(EmailNormalizer.normalize(email)).orElseThrow();
        Instant now = Instant.now();
        Household owned = householdRepository.save(Household.createActive(user.getId(), "Owned", now));
        householdMembershipRepository.save(HouseholdMembership.createOwner(owned, user.getId(), now));

        assertDoesNotThrow(() -> planLimitService.assertCanJoinHousehold(user.getId()));
    }

    @Test
    void concurrentCreatesSerializeForFreeOwnedCap() throws Exception {
        String email = "conc-create+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);
        var user = userAccountRepository.findByEmailNormalized(EmailNormalizer.normalize(email)).orElseThrow();

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger created = new AtomicInteger();
        AtomicInteger conflict = new AtomicInteger();

        Runnable attempt = () -> {
            ready.countDown();
            try {
                start.await(5, TimeUnit.SECONDS);
                int status = mockMvc.perform(post("/api/v1/households")
                                .header("Authorization", "Bearer " + session.accessToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"Race " + Thread.currentThread().getId() + "\"}"))
                        .andReturn()
                        .getResponse()
                        .getStatus();
                if (status == 201) {
                    created.incrementAndGet();
                } else if (status == 409) {
                    conflict.incrementAndGet();
                }
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        };

        pool.submit(attempt);
        pool.submit(attempt);
        ready.await(5, TimeUnit.SECONDS);
        start.countDown();
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        assertEquals(1, created.get());
        assertEquals(1, conflict.get());
        assertEquals(1, planLimitService.counts(user.getId()).owned());
    }

    @Test
    void premiumPlanAllowsHigherCaps() throws Exception {
        String email = "premium+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);
        var user = userAccountRepository.findByEmailNormalized(EmailNormalizer.normalize(email)).orElseThrow();
        jdbcTemplate.update("UPDATE app_user SET plan_code = ? WHERE id = ?", UserPlan.PREMIUM.name(), user.getId());

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/v1/households")
                            .header("Authorization", "Bearer " + session.accessToken())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"Owned " + i + "\"}"))
                    .andExpect(status().isCreated());
        }
        mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sixth\"}"))
                .andExpect(status().isConflict());
    }
}