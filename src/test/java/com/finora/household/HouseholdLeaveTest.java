package com.finora.household;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class HouseholdLeaveTest {

    private static final String PASSWORD = "Secret1!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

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
    void memberLeavesAndLosesAccess() throws Exception {
        String ownerEmail = "leave-owner+" + java.util.UUID.randomUUID() + "@example.com";
        String memberEmail = "leave-member+" + java.util.UUID.randomUUID() + "@example.com";
        var ownerSession = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var memberSession = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, memberEmail, PASSWORD);
        String householdId = createHousehold(ownerSession.accessToken(), "Shared");
        String code = generateInvitation(ownerSession.accessToken(), householdId);
        redeem(memberSession.accessToken(), code);

        mockMvc.perform(post("/api/v1/households/" + householdId + "/leave")
                        .header("Authorization", "Bearer " + memberSession.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + memberSession.accessToken()))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + ownerSession.accessToken()))
                .andExpect(status().isOk());
    }

    @Test
    void ownerWithMembersMustTransferBeforeLeave() throws Exception {
        String ownerEmail = "leave-own+" + java.util.UUID.randomUUID() + "@example.com";
        String memberEmail = "leave-own-m+" + java.util.UUID.randomUUID() + "@example.com";
        var ownerSession = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var memberSession = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, memberEmail, PASSWORD);
        var memberUser = userAccountRepository
                .findByEmailNormalized(EmailNormalizer.normalize(memberEmail))
                .orElseThrow();

        String householdId = createHousehold(ownerSession.accessToken(), "Xfer Needed");
        redeem(memberSession.accessToken(), generateInvitation(ownerSession.accessToken(), householdId));

        mockMvc.perform(post("/api/v1/households/" + householdId + "/leave")
                        .header("Authorization", "Bearer " + ownerSession.accessToken()))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/households/" + householdId + "/transfer-ownership")
                        .header("Authorization", "Bearer " + ownerSession.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetUserId\":\"" + memberUser.getId() + "\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/households/" + householdId + "/leave")
                        .header("Authorization", "Bearer " + ownerSession.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + ownerSession.accessToken()))
                .andExpect(status().isNotFound());
    }

    @Test
    void soleOwnerLeaveArchivesHousehold() throws Exception {
        var session = IdentityAuthTestSupport.registerAndLoginMobile(
                mockMvc, "sole-leave+" + java.util.UUID.randomUUID() + "@example.com", PASSWORD);
        String householdId = createHousehold(session.accessToken(), "Solo");

        mockMvc.perform(post("/api/v1/households/" + householdId + "/leave")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ARCHIVED"));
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