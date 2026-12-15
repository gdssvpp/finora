package com.finora.category;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
class HouseholdCategoryTest {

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
    void ownerCreatesCustomCategory() throws Exception {
        String ownerEmail = "cat+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Cat HH");

        mockMvc.perform(post("/api/v1/households/" + householdId + "/categories")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  Pets  \"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Pets"));
    }

    @Test
    void rejectsDuplicateNormalizedName() throws Exception {
        String ownerEmail = "dup+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Dup HH");
        createCategory(owner.accessToken(), householdId, "Groceries");

        mockMvc.perform(post("/api/v1/households/" + householdId + "/categories")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  groceries \"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsReservedDefaultName() throws Exception {
        String ownerEmail = "res+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Res HH");

        mockMvc.perform(post("/api/v1/households/" + householdId + "/categories")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Moradia\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void memberWithoutPermissionCannotManage() throws Exception {
        String ownerEmail = "mcat+" + UUID.randomUUID() + "@example.com";
        String memberEmail = "mcat-m+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var member = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, memberEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Perm Cat");
        String code = invite(owner.accessToken(), householdId);
        redeem(member.accessToken(), code);

        mockMvc.perform(post("/api/v1/households/" + householdId + "/categories")
                        .header("Authorization", "Bearer " + member.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Denied\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsTwentyFirstCustomCategory() throws Exception {
        String ownerEmail = "cap+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Cap HH");
        for (int i = 0; i < 20; i++) {
            createCategory(owner.accessToken(), householdId, "Slot " + i);
        }

        mockMvc.perform(post("/api/v1/households/" + householdId + "/categories")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"One too many\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void sameNameAllowedInDifferentHouseholds() throws Exception {
        String ownerAEmail = "xh-a+" + UUID.randomUUID() + "@example.com";
        String ownerBEmail = "xh-b+" + UUID.randomUUID() + "@example.com";
        var ownerA = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerAEmail, PASSWORD);
        var ownerB = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerBEmail, PASSWORD);
        String householdA = createHousehold(ownerA.accessToken(), "HH A");
        String householdB = createHousehold(ownerB.accessToken(), "HH B");
        createCategory(ownerA.accessToken(), householdA, "Shared Label");

        mockMvc.perform(post("/api/v1/households/" + householdB + "/categories")
                        .header("Authorization", "Bearer " + ownerB.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Shared Label\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void softDeleteFreesNameForReuse() throws Exception {
        String ownerEmail = "del+" + UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        String householdId = createHousehold(owner.accessToken(), "Del HH");
        String categoryId = createCategory(owner.accessToken(), householdId, "Temp");

        mockMvc.perform(delete("/api/v1/households/" + householdId + "/categories/" + categoryId)
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/households/" + householdId + "/categories")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Temp\"}"))
                .andExpect(status().isCreated());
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

    private String createCategory(String token, String householdId, String name) throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/households/" + householdId + "/categories")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(created.getResponse().getContentAsString(), "$.id");
    }

    private String invite(String ownerToken, String householdId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/households/" + householdId + "/invitations")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.code");
    }

    private void redeem(String memberToken, String code) throws Exception {
        mockMvc.perform(post("/api/v1/household-invitations/redeem")
                        .header("Authorization", "Bearer " + memberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\"}"))
                .andExpect(status().isNoContent());
    }
}