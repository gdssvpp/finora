package com.finora.household;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import com.finora.identity.EmailNormalizer;
import com.finora.identity.UserAccountRepository;
import com.finora.identity.support.IdentityAuthTestSupport;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import com.jayway.jsonpath.JsonPath;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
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
        String ownerEmail = "inv-owner+" + java.util.UUID.randomUUID() + "@example.com";
        String joinerEmail = "inv-join+" + java.util.UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var joiner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, joinerEmail, PASSWORD);

        MvcResult household = mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Invite HH\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String householdId = JsonPath.read(household.getResponse().getContentAsString(), "$.id");

        MvcResult codeResponse = mockMvc.perform(post("/api/v1/households/" + householdId + "/invitations")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").isNotEmpty())
                .andReturn();
        String code = JsonPath.read(codeResponse.getResponse().getContentAsString(), "$.code");

        mockMvc.perform(post("/api/v1/household-invitations/redeem")
                        .header("Authorization", "Bearer " + joiner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + joiner.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("MEMBER"));
    }

    @Test
    void fiveFailedRedemptionsBlockFurtherAttempts() throws Exception {
        String email = "inv-rate+" + java.util.UUID.randomUUID() + "@example.com";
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
        String ownerEmail = "inv-cancel+" + java.util.UUID.randomUUID() + "@example.com";
        String joinerEmail = "inv-cancel-j+" + java.util.UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var joiner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, joinerEmail, PASSWORD);

        String householdId = JsonPath.read(
                mockMvc.perform(post("/api/v1/households")
                                .header("Authorization", "Bearer " + owner.accessToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"Cancel HH\"}"))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString(),
                "$.id");

        String code = JsonPath.read(
                mockMvc.perform(post("/api/v1/households/" + householdId + "/invitations")
                                .header("Authorization", "Bearer " + owner.accessToken()))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString(),
                "$.code");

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
        String email = "inv-bad+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/household-invitations/redeem")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"totally-invalid-code\"}"))
                .andExpect(status().isNotFound());
    }

}