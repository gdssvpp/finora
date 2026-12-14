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
import java.time.temporal.ChronoUnit;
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
class HouseholdArchiveTest {

    private static final String PASSWORD = "Secret1!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    @Autowired
    private UserAccountRepository userAccountRepository;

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
    void ownerArchivesAndCanStillViewDuringWindow() throws Exception {
        var session = register("arch-view");
        String householdId = createHousehold(session.accessToken(), "Archive Me");

        mockMvc.perform(post("/api/v1/households/" + householdId + "/archive")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ARCHIVED"));

        mockMvc.perform(patch("/api/v1/households/" + householdId)
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New Name\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void doubleArchiveIsRejected() throws Exception {
        var session = register("arch-twice");
        String householdId = createHousehold(session.accessToken(), "Twice");

        mockMvc.perform(post("/api/v1/households/" + householdId + "/archive")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/v1/households/" + householdId + "/archive")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isConflict());
    }

    @Test
    void reactivateBlockedWhenOwnedBucketFull() throws Exception {
        var session = register("react-owned");
        String archivedId = createHousehold(session.accessToken(), "Archived Owned");
        mockMvc.perform(post("/api/v1/households/" + archivedId + "/archive")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isNoContent());
        createHousehold(session.accessToken(), "Other Owned");

        mockMvc.perform(post("/api/v1/households/" + archivedId + "/reactivate")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isConflict());
    }

    @Test
    void reactivateNeedsFreePlanSlot() throws Exception {
        String email = "react-slot+" + java.util.UUID.randomUUID() + "@example.com";
        String hostEmail = "react-host+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);
        var hostSession = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, hostEmail, PASSWORD);

        String archivedId = createHousehold(session.accessToken(), "To Reactivate");
        mockMvc.perform(post("/api/v1/households/" + archivedId + "/archive")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isNoContent());

        String replacementId = createHousehold(session.accessToken(), "Replacement Owned");
        String hostHouseholdId = createHousehold(hostSession.accessToken(), "Host House");
        redeem(session.accessToken(), generateInvitation(hostSession.accessToken(), hostHouseholdId));

        mockMvc.perform(post("/api/v1/households/" + archivedId + "/reactivate")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/households/" + hostHouseholdId + "/leave")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/households/" + replacementId + "/archive")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/households/" + archivedId + "/reactivate")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/households/" + archivedId)
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void reactivateAfterWindowEndsIsRejected() throws Exception {
        var session = register("arch-expired");
        String householdId = createHousehold(session.accessToken(), "Expired");

        mockMvc.perform(post("/api/v1/households/" + householdId + "/archive")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isNoContent());

        Instant expired =
                Instant.now().minus(HouseholdArchivePolicy.RECOVERY_WINDOW_HOURS + 1, ChronoUnit.HOURS);
        jdbcTemplate.update("UPDATE household SET archived_at = ? WHERE id = ?", expired, householdId);

        mockMvc.perform(post("/api/v1/households/" + householdId + "/reactivate")
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isConflict());
    }

    private IdentityAuthTestSupport.MobileSession register(String prefix) throws Exception {
        String email = prefix + "+" + java.util.UUID.randomUUID() + "@example.com";
        return IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);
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

    private String createHousehold(String token, String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/households")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }
}