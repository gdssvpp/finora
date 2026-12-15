package com.finora.card;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class HouseholdCardTest {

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
    void householdCardIsVisibleToMemberNotInPersonalRegistry() throws Exception {
        String ownerEmail = "hc+" + UUID.randomUUID() + "@example.com";
        String memberEmail = "hc-m+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var member = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, memberEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Cards");
        inviteAndRedeem(owner.accessToken(), member.accessToken(), householdId);

        mockMvc.perform(post("/api/v1/households/" + householdId + "/cards")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Shared Credit",
                                  "type":"CREDIT",
                                  "lastFourDigits":"9999",
                                  "expirationDate":"2032-01-31",
                                  "closingDay":5,
                                  "dueDay":12
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/households/" + householdId + "/cards")
                        .header("Authorization", "Bearer " + member.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lastFourDigits").value("9999"));

        mockMvc.perform(get("/api/v1/users/me/cards").header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void rejectsInvalidCreditCycleOnHouseholdEndpoint() throws Exception {
        String ownerEmail = "hc-cycle+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Cycle");

        mockMvc.perform(post("/api/v1/households/" + householdId + "/cards")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Bad Closing",
                                  "type":"CREDIT",
                                  "lastFourDigits":"2222",
                                  "expirationDate":"2031-01-01",
                                  "closingDay":0,
                                  "dueDay":15
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void debitHouseholdCardRejectsCycleFields() throws Exception {
        String ownerEmail = "hc-debit+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Debit HH");

        mockMvc.perform(post("/api/v1/households/" + householdId + "/cards")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Household Debit",
                                  "type":"DEBIT",
                                  "lastFourDigits":"4321",
                                  "expirationDate":"2030-12-31",
                                  "closingDay":10,
                                  "dueDay":20
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void memberWithoutCardManageCannotCreate() throws Exception {
        String ownerEmail = "hc-mgmt+" + UUID.randomUUID() + "@example.com";
        String memberEmail = "hc-mgmt-m+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var member = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, memberEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Mgmt");
        inviteAndRedeem(owner.accessToken(), member.accessToken(), householdId);

        mockMvc.perform(post("/api/v1/households/" + householdId + "/cards")
                        .header("Authorization", "Bearer " + member.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Nope",
                                  "type":"DEBIT",
                                  "lastFourDigits":"0001",
                                  "expirationDate":"2030-12-31"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void outsiderCannotListHouseholdCards() throws Exception {
        String ownerEmail = "hc-out+" + UUID.randomUUID() + "@example.com";
        String outsiderEmail = "hc-out2+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var outsider = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, outsiderEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Private");

        mockMvc.perform(get("/api/v1/households/" + householdId + "/cards")
                        .header("Authorization", "Bearer " + outsider.accessToken()))
                .andExpect(status().isNotFound());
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