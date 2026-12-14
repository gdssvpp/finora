package com.finora.household;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class HouseholdPermissionTest {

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
    private HouseholdPermissionService householdPermissionService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(correlationIdFilter)
                .apply(springSecurity())
                .build();
    }

    @Test
    void ownerGrantsAuditViewToMember() throws Exception {
        String ownerEmail = "perm+" + java.util.UUID.randomUUID() + "@example.com";
        String memberEmail = "perm-m+" + java.util.UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, memberEmail, PASSWORD);
        var memberUser = userAccountRepository
                .findByEmailNormalized(EmailNormalizer.normalize(memberEmail))
                .orElseThrow();

        MvcResult created = mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Perm HH\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String householdId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");
        var household = householdRepository.findById(java.util.UUID.fromString(householdId)).orElseThrow();
        householdMembershipRepository.save(
                HouseholdMembership.createMember(household, memberUser.getId(), Instant.now()));

        assertThat(householdPermissionService.hasPermission(
                        memberUser.getId(), household.getId(), HouseholdPermissionKey.AUDIT_VIEW))
                .isFalse();

        mockMvc.perform(put("/api/v1/households/" + householdId + "/members/" + memberUser.getId() + "/permissions")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"permission\":\"AUDIT_VIEW\",\"granted\":true}"))
                .andExpect(status().isNoContent());

        assertThat(householdPermissionService.hasPermission(
                        memberUser.getId(), household.getId(), HouseholdPermissionKey.AUDIT_VIEW))
                .isTrue();
    }
}