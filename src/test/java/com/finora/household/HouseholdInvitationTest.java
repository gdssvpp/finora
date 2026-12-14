package com.finora.household;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import com.jayway.jsonpath.JsonPath;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class HouseholdInvitationTest {

    private static final String PASSWORD = "Secret1!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private InvitationRedemptionFailureRepository invitationRedemptionFailureRepository;

    @Autowired
    private HouseholdMembershipRepository householdMembershipRepository;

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
    void memberJoinsWithValidCode() throws Exception {
        var owner = register("inv-owner");
        var joiner = register("inv-join");
        String householdId = createHousehold(owner.accessToken(), "Invite HH");
        String code = generateInvitation(owner.accessToken(), householdId);

        redeem(joiner.accessToken(), code);

        mockMvc.perform(get("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + joiner.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("MEMBER"));
    }

    @Test
    void twoJoinersWithTwoSeatsBothBecomeMembers() throws Exception {
        var owner = register("inv-ac3-owner");
        String householdId = createHousehold(owner.accessToken(), "Two Seats");
        String code = generateInvitation(owner.accessToken(), householdId);
        fillWithMembersViaCode(owner.accessToken(), code, 7);

        var joinerA = register("inv-ac3-a");
        var joinerB = register("inv-ac3-b");
        redeem(joinerA.accessToken(), code);
        redeem(joinerB.accessToken(), code);

        assertEquals(10, householdMembershipRepository.countMembers(UUID.fromString(householdId)));
    }

    @Test
    void concurrentRedeemOnLastSeatReturnsFullHouseholdMessage() throws Exception {
        var owner = register("inv-ac4-owner");
        String householdId = createHousehold(owner.accessToken(), "Last Seat");
        String code = generateInvitation(owner.accessToken(), householdId);
        fillWithMembersViaCode(owner.accessToken(), code, 8);

        var joinerA = register("inv-ac4-a");
        var joinerB = register("inv-ac4-b");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger full = new AtomicInteger();

        pool.submit(() -> runRedeem(joinerA.accessToken(), code, ready, start, success, full));
        pool.submit(() -> runRedeem(joinerB.accessToken(), code, ready, start, success, full));
        ready.await(5, TimeUnit.SECONDS);
        start.countDown();
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        assertEquals(1, success.get());
        assertEquals(1, full.get());
        assertEquals(10, householdMembershipRepository.countMembers(UUID.fromString(householdId)));

        var lateJoiner = register("inv-ac4-late");
        mockMvc.perform(post("/api/v1/household-invitations/redeem")
                        .header("Authorization", "Bearer " + lateJoiner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(HouseholdFullException.MESSAGE));
    }

    @Test
    void expiredCancelledAndArchivedCodesDoNotRevealHousehold() throws Exception {
        var owner = register("inv-ac5-owner");
        String householdId = createHousehold(owner.accessToken(), "Secret Name HH");
        String code = generateInvitation(owner.accessToken(), householdId);
        var joiner = register("inv-ac5-join");

        jdbcTemplate.update(
                "UPDATE household_invitation SET expires_at = ? WHERE household_id = ?",
                Instant.now().minus(1, ChronoUnit.MINUTES),
                householdId);
        assertRedeemNotFoundWithoutHouseholdDetail(joiner.accessToken(), code, "Secret Name HH");

        code = generateInvitation(owner.accessToken(), householdId);
        mockMvc.perform(post("/api/v1/households/" + householdId + "/invitations/cancel")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isNoContent());
        assertRedeemNotFoundWithoutHouseholdDetail(joiner.accessToken(), code, "Secret Name HH");

        code = generateInvitation(owner.accessToken(), householdId);
        mockMvc.perform(post("/api/v1/households/" + householdId + "/archive")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isNoContent());
        assertRedeemNotFoundWithoutHouseholdDetail(joiner.accessToken(), code, "Secret Name HH");
    }

    @Test
    void existingMemberRedeemDoesNotDuplicateMembership() throws Exception {
        var owner = register("inv-ac6-owner");
        var joiner = register("inv-ac6-join");
        String householdId = createHousehold(owner.accessToken(), "Dup HH");
        String code = generateInvitation(owner.accessToken(), householdId);

        redeem(joiner.accessToken(), code);
        long membersAfterFirst = householdMembershipRepository.countMembers(UUID.fromString(householdId));

        redeem(joiner.accessToken(), code);
        assertEquals(membersAfterFirst, householdMembershipRepository.countMembers(UUID.fromString(householdId)));
    }

    @Test
    void generateCancelAndRedeemWriteAuditEvents() throws Exception {
        var owner = register("inv-ac8-owner");
        var joiner = register("inv-ac8-join");
        String householdId = createHousehold(owner.accessToken(), "Audit HH");

        generateInvitation(owner.accessToken(), householdId);
        mockMvc.perform(post("/api/v1/households/" + householdId + "/invitations/cancel")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isNoContent());

        String code = generateInvitation(owner.accessToken(), householdId);
        redeem(joiner.accessToken(), code);

        mockMvc.perform(get("/api/v1/households/" + householdId + "/audit-events")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.action == 'HOUSEHOLD_INVITATION_GENERATED')]").exists())
                .andExpect(jsonPath("$[?(@.action == 'HOUSEHOLD_INVITATION_CANCELLED')]").exists())
                .andExpect(jsonPath("$[?(@.action == 'HOUSEHOLD_INVITATION_REDEEMED')]").exists());
    }

    @Test
    void fiveFailedRedemptionsBlockFurtherAttempts() throws Exception {
        String email = "inv-rate+" + UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);
        var user = userAccountRepository.findByEmailNormalized(EmailNormalizer.normalize(email)).orElseThrow();
        Instant since = Instant.now().minus(HouseholdInvitationService.FAILURE_WINDOW_MINUTES, ChronoUnit.MINUTES);

        for (int attempt = 0; attempt < 5; attempt++) {
            mockMvc.perform(post("/api/v1/household-invitations/redeem")
                            .header("Authorization", "Bearer " + session.accessToken())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"code\":\"bad-code-" + attempt + "\"}"))
                    .andExpect(status().isNotFound());
        }
        assertEquals(
                5, invitationRedemptionFailureRepository.countFailuresSince(user.getId(), since));

        mockMvc.perform(post("/api/v1/household-invitations/redeem")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"bad-code-6th\"}"))
                .andExpect(status().isNotFound());

        assertEquals(
                5, invitationRedemptionFailureRepository.countFailuresSince(user.getId(), since));
        assertEquals(0, householdMembershipRepository.countActiveByUserId(user.getId()));
    }

    @Test
    void ownerCancelsInvitationWithoutIssuingNewCode() throws Exception {
        var owner = register("inv-cancel");
        var joiner = register("inv-cancel-j");
        String householdId = createHousehold(owner.accessToken(), "Cancel HH");
        String code = generateInvitation(owner.accessToken(), householdId);

        mockMvc.perform(post("/api/v1/households/" + householdId + "/invitations/cancel")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/household-invitations/redeem")
                        .header("Authorization", "Bearer " + joiner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidCodeDoesNotRevealHousehold() throws Exception {
        var session = register("inv-bad");
        mockMvc.perform(post("/api/v1/household-invitations/redeem")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"totally-invalid-code\"}"))
                .andExpect(status().isNotFound());
    }

    private void runRedeem(
            String token,
            String code,
            CountDownLatch ready,
            CountDownLatch start,
            AtomicInteger success,
            AtomicInteger full) {
        try {
            ready.countDown();
            start.await(5, TimeUnit.SECONDS);
            int status = mockMvc.perform(post("/api/v1/household-invitations/redeem")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"code\":\"" + code + "\"}"))
                    .andReturn()
                    .getResponse()
                    .getStatus();
            if (status == 204) {
                success.incrementAndGet();
            } else if (status == 409) {
                full.incrementAndGet();
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private void assertRedeemNotFoundWithoutHouseholdDetail(String token, String code, String secretName)
            throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/household-invitations/redeem")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\"}"))
                .andExpect(status().isNotFound())
                .andReturn();
        String body = result.getResponse().getContentAsString();
        if (body.contains(secretName)) {
            throw new AssertionError("Response leaked household name");
        }
    }

    private void fillWithMembersViaCode(String ownerToken, String code, int extraMembers) throws Exception {
        for (int i = 0; i < extraMembers; i++) {
            String email = "fill+" + UUID.randomUUID() + "@example.com";
            var joiner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);
            redeem(joiner.accessToken(), code);
        }
    }

    private IdentityAuthTestSupport.MobileSession register(String prefix) throws Exception {
        String email = prefix + "+" + UUID.randomUUID() + "@example.com";
        return IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);
    }

    private String createHousehold(String token, String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    private String generateInvitation(String ownerToken, String householdId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/households/" + householdId + "/invitations")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.code");
    }

    private void redeem(String token, String code) throws Exception {
        mockMvc.perform(post("/api/v1/household-invitations/redeem")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\"}"))
                .andExpect(status().isNoContent());
    }
}