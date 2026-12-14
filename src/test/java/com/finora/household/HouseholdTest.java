package com.finora.household;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class HouseholdTest {

    private static final String PASSWORD = "Secret1!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    @Autowired
    private HouseholdRepository householdRepository;

    @Autowired
    private HouseholdMembershipRepository householdMembershipRepository;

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
    void createListAndGetHouseholdAsOwner() throws Exception {
        String email = "hh+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"  Nossa Casa  "}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Nossa Casa"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.role").value("OWNER"));

        mockMvc.perform(get("/api/v1/households")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Nossa Casa"));

        String householdId = JsonPath.read(
                mockMvc.perform(get("/api/v1/households")
                                .header("Authorization", "Bearer " + session.accessToken()))
                        .andReturn()
                        .getResponse()
                        .getContentAsString(),
                "$[0].id");

        mockMvc.perform(get("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("OWNER"));
    }

    @Test
    void nonMemberCannotSeeHousehold() throws Exception {
        String ownerEmail = "owner-hh+" + java.util.UUID.randomUUID() + "@example.com";
        String otherEmail = "other-hh+" + java.util.UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var other = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, otherEmail, PASSWORD);

        MvcResult created = mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Private\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String householdId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + other.accessToken()))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidNameIsRejected() throws Exception {
        String email = "bad-hh+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void freePlanRejectsSecondOwnedHousehold() throws Exception {
        String email = "limit+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"First\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Second\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Plan household limit reached"));
    }

    @Test
    void ownerCanRenameMemberCannot() throws Exception {
        String ownerEmail = "rename+" + java.util.UUID.randomUUID() + "@example.com";
        String memberEmail = "member+" + java.util.UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var member = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, memberEmail, PASSWORD);

        MvcResult created = mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Before\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String householdId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        var household = householdRepository.findById(java.util.UUID.fromString(householdId)).orElseThrow();
        var memberUser = userAccountRepository
                .findByEmailNormalized(EmailNormalizer.normalize(memberEmail))
                .orElseThrow();
        householdMembershipRepository.save(
                HouseholdMembership.createMember(household, memberUser.getId(), Instant.now()));

        mockMvc.perform(patch("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"After\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("After"));

        mockMvc.perform(patch("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + member.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Hacked\"}"))
                .andExpect(status().isForbidden());
    }
}