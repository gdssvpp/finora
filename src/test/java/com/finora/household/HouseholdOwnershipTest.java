package com.finora.household;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class HouseholdOwnershipTest {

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

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(correlationIdFilter)
                .apply(springSecurity())
                .build();
    }

    @Test
    void ownerTransfersToMember() throws Exception {
        String ownerEmail = "xfer+" + java.util.UUID.randomUUID() + "@example.com";
        String memberEmail = "xfer-m+" + java.util.UUID.randomUUID() + "@example.com";
        var ownerSession = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var memberSession = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, memberEmail, PASSWORD);
        var memberUser = userAccountRepository
                .findByEmailNormalized(EmailNormalizer.normalize(memberEmail))
                .orElseThrow();

        MvcResult created = mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + ownerSession.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Transfer Me\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String householdId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");
        var household = householdRepository.findById(java.util.UUID.fromString(householdId)).orElseThrow();
        householdMembershipRepository.save(
                HouseholdMembership.createMember(household, memberUser.getId(), Instant.now()));

        mockMvc.perform(post("/api/v1/households/" + householdId + "/transfer-ownership")
                        .header("Authorization", "Bearer " + ownerSession.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetUserId\":\"" + memberUser.getId() + "\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/households/" + householdId + "/transfer-ownership")
                        .header("Authorization", "Bearer " + ownerSession.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetUserId\":\"" + memberUser.getId() + "\"}"))
                .andExpect(status().isForbidden());

        var formerOwner = userAccountRepository
                .findByEmailNormalized(EmailNormalizer.normalize(ownerEmail))
                .orElseThrow();
        var formerMembership = householdMembershipRepository
                .findByHousehold_IdAndUserId(java.util.UUID.fromString(householdId), formerOwner.getId())
                .orElseThrow();
        var newOwnerMembership = householdMembershipRepository
                .findByHousehold_IdAndUserId(java.util.UUID.fromString(householdId), memberUser.getId())
                .orElseThrow();
        org.assertj.core.api.Assertions.assertThat(formerMembership.getRole()).isEqualTo(HouseholdRole.MEMBER);
        org.assertj.core.api.Assertions.assertThat(newOwnerMembership.getRole()).isEqualTo(HouseholdRole.OWNER);
    }
}