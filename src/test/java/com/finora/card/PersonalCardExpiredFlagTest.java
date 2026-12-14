package com.finora.card;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import com.finora.identity.support.IdentityAuthTestSupport;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import com.finora.shared.time.FinoraTime;
import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.Instant;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
@Import(PersonalCardExpiredFlagTest.FixedSaoPauloClock.class)
class PersonalCardExpiredFlagTest {

    private static final String PASSWORD = "Secret1!";
    private static final ZonedDateTime TODAY_IN_SP =
            ZonedDateTime.of(2030, 2, 1, 12, 0, 0, 0, FinoraTime.DISPLAY_ZONE);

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
    void listAndGetExposeExpiredFlagPerFr6() throws Exception {
        String email = "exp+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        MvcResult stillValid = mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Still Valid",
                                  "type":"DEBIT",
                                  "lastFourDigits":"1001",
                                  "expirationDate":"2030-02-01"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.expired").value(false))
                .andReturn();
        String validId = JsonPath.read(stillValid.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Past Expiration",
                                  "type":"DEBIT",
                                  "lastFourDigits":"1002",
                                  "expirationDate":"2030-01-31"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.expired").value(true));

        mockMvc.perform(get("/api/v1/users/me/cards/" + validId)
                        .header("Authorization", "Bearer " + session.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expired").value(false));
    }

    @TestConfiguration
    static class FixedSaoPauloClock {

        @Bean
        @Primary
        Clock clock() {
            return Clock.fixed(TODAY_IN_SP.toInstant(), TODAY_IN_SP.getZone());
        }
    }
}