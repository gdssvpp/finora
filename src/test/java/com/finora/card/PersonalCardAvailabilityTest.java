package com.finora.card;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import com.finora.identity.support.IdentityAuthTestSupport;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class PersonalCardAvailabilityTest {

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
    void ownerSharesPersonalCardWithHousehold() throws Exception {
        String ownerEmail = "pca+" + UUID.randomUUID() + "@example.com";
        String memberEmail = "pca-m+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var member = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, memberEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Share");
        inviteAndRedeem(owner.accessToken(), member.accessToken(), householdId);
        String cardId = createPersonalCard(owner.accessToken());

        mockMvc.perform(put("/api/v1/users/me/cards/" + cardId + "/household-availability")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"householdId\":\"" + householdId + "\",\"available\":true}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/households/" + householdId + "/available-personal-cards")
                        .header("Authorization", "Bearer " + member.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(cardId));
    }

    @Test
    void nonOwnerCannotChangeAvailability() throws Exception {
        String ownerEmail = "pca2+" + UUID.randomUUID() + "@example.com";
        String memberEmail = "pca2-m+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var member = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, memberEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Share2");
        inviteAndRedeem(owner.accessToken(), member.accessToken(), householdId);
        String cardId = createPersonalCard(owner.accessToken());

        mockMvc.perform(put("/api/v1/users/me/cards/" + cardId + "/household-availability")
                        .header("Authorization", "Bearer " + member.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"householdId\":\"" + householdId + "\",\"available\":true}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void leaveRevokesPersonalCardAvailability() throws Exception {
        String ownerEmail = "pca-leave+" + UUID.randomUUID() + "@example.com";
        String memberEmail = "pca-leave-m+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var member = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, memberEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Leave Share");
        inviteAndRedeem(owner.accessToken(), member.accessToken(), householdId);
        String cardId = createPersonalCard(member.accessToken());

        mockMvc.perform(put("/api/v1/users/me/cards/" + cardId + "/household-availability")
                        .header("Authorization", "Bearer " + member.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"householdId\":\"" + householdId + "\",\"available\":true}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/households/" + householdId + "/leave")
                        .header("Authorization", "Bearer " + member.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/households/" + householdId + "/available-personal-cards")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void cannotShareToHouseholdWhereNotMember() throws Exception {
        String ownerEmail = "pca-nm+" + UUID.randomUUID() + "@example.com";
        String otherOwnerEmail = "pca-other+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var otherOwner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, otherOwnerEmail, PASSWORD);
        createHousehold(owner.accessToken(), "Mine");
        String otherHousehold = createHousehold(otherOwner.accessToken(), "Theirs");
        String cardId = createPersonalCard(owner.accessToken());

        mockMvc.perform(put("/api/v1/users/me/cards/" + cardId + "/household-availability")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"householdId\":\"" + otherHousehold + "\",\"available\":true}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void revokeInOneHouseholdLeavesOtherUnchanged() throws Exception {
        String ownerEmail = "pca-multi+" + UUID.randomUUID() + "@example.com";
        String hostEmail = "pca-host+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var host = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, hostEmail, PASSWORD);
        String householdA = createHousehold(owner.accessToken(), "Multi A");
        String householdB = joinHousehold(host.accessToken(), owner.accessToken());
        String cardId = createPersonalCard(owner.accessToken());

        setAvailable(owner.accessToken(), cardId, householdA, true);
        setAvailable(owner.accessToken(), cardId, householdB, true);
        setAvailable(owner.accessToken(), cardId, householdA, false);

        mockMvc.perform(get("/api/v1/households/" + householdA + "/available-personal-cards")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(get("/api/v1/households/" + householdB + "/available-personal-cards")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(cardId));
    }

    @Test
    void removingAvailabilityHidesCardFromHousehold() throws Exception {
        String ownerEmail = "pca3+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Share3");
        String cardId = createPersonalCard(owner.accessToken());

        mockMvc.perform(put("/api/v1/users/me/cards/" + cardId + "/household-availability")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"householdId\":\"" + householdId + "\",\"available\":true}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(put("/api/v1/users/me/cards/" + cardId + "/household-availability")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"householdId\":\"" + householdId + "\",\"available\":false}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/households/" + householdId + "/available-personal-cards")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    private String createHousehold(String token, String name) throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(created.getResponse().getContentAsString(), "$.id");
    }

    private String createPersonalCard(String token) throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"My Debit",
                                  "type":"DEBIT",
                                  "lastFourDigits":"1111",
                                  "expirationDate":"2030-12-31"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(created.getResponse().getContentAsString(), "$.id");
    }

    private String joinHousehold(String hostToken, String memberToken) throws Exception {
        String householdId = createHousehold(hostToken, "Joined");
        inviteAndRedeem(hostToken, memberToken, householdId);
        return householdId;
    }

    private void setAvailable(String token, String cardId, String householdId, boolean available) throws Exception {
        mockMvc.perform(put("/api/v1/users/me/cards/" + cardId + "/household-availability")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"householdId\":\"" + householdId + "\",\"available\":" + available + "}"))
                .andExpect(status().isNoContent());
    }

    private void inviteAndRedeem(String ownerToken, String memberToken, String householdId) throws Exception {
        MvcResult inv = mockMvc.perform(post("/api/v1/households/" + householdId + "/invitations")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andReturn();
        String code = JsonPath.read(inv.getResponse().getContentAsString(), "$.code");
        mockMvc.perform(post("/api/v1/household-invitations/redeem")
                        .header("Authorization", "Bearer " + memberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\"}"))
                .andExpect(status().isNoContent());
    }
}