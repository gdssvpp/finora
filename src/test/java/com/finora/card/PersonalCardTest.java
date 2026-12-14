package com.finora.card;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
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
class PersonalCardTest {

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
    void debitCardHasNoCycleFields() throws Exception {
        String email = "debit+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Debit Wallet",
                                  "type":"DEBIT",
                                  "lastFourDigits":"4321",
                                  "expirationDate":"2030-12-31"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("DEBIT"))
                .andExpect(jsonPath("$.closingDay").doesNotExist())
                .andExpect(jsonPath("$.dueDay").doesNotExist())
                .andExpect(jsonPath("$.creditLimit").doesNotExist());
    }

    @Test
    void creditCardStoresCycleAndLimit() throws Exception {
        String email = "credit+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Main Credit",
                                  "type":"CREDIT",
                                  "lastFourDigits":"1234",
                                  "expirationDate":"2031-06-30",
                                  "closingDay":10,
                                  "dueDay":17,
                                  "creditLimit":"1500.00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.closingDay").value(10))
                .andExpect(jsonPath("$.dueDay").value(17))
                .andExpect(jsonPath("$.creditLimit").value("1500.00"));
    }

    @Test
    void rejectsInvalidCreditCycleDays() throws Exception {
        String email = "cycle+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + session.accessToken())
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

        mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Bad Due",
                                  "type":"CREDIT",
                                  "lastFourDigits":"3333",
                                  "expirationDate":"2031-01-01",
                                  "closingDay":10,
                                  "dueDay":32
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Missing Cycle",
                                  "type":"CREDIT",
                                  "lastFourDigits":"4444",
                                  "expirationDate":"2031-01-01",
                                  "dueDay":15
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsFormattedPrimaryAccountNumberInCardName() throws Exception {
        String email = "pan-fmt+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        for (String name : new String[] {"4111 1111 1111 1111", "4111-1111-1111-1111"}) {
            mockMvc.perform(post("/api/v1/users/me/cards")
                            .header("Authorization", "Bearer " + session.accessToken())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(
                                    """
                                    {
                                      "name":"%s",
                                      "type":"DEBIT",
                                      "lastFourDigits":"9999",
                                      "expirationDate":"2030-01-01"
                                    }
                                    """
                                            .formatted(name)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Card credentials are not accepted"));
        }
    }

    @Test
    void rejectsPrimaryAccountNumberInCardName() throws Exception {
        String email = "pan-name+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"4111111111111111",
                                  "type":"DEBIT",
                                  "lastFourDigits":"9999",
                                  "expirationDate":"2030-01-01"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Card credentials are not accepted"));
    }

    @Test
    void rejectsUnknownPropertyWithoutEchoingSubmittedKey() throws Exception {
        String email = "unk-key+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Wallet",
                                  "type":"DEBIT",
                                  "lastFourDigits":"9999",
                                  "expirationDate":"2030-01-01",
                                  "4111111111111111":"x"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported request property"));
    }

    @Test
    void rejectsPanLikeFields() throws Exception {
        String email = "pan+" + java.util.UUID.randomUUID() + "@example.com";
        var session = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, email, PASSWORD);

        mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + session.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Bad",
                                  "type":"DEBIT",
                                  "lastFourDigits":"9999",
                                  "expirationDate":"2030-01-01",
                                  "pan":"4111111111111111"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anotherUserCannotMutateForeignCard() throws Exception {
        String ownerEmail = "owner+" + java.util.UUID.randomUUID() + "@example.com";
        String otherEmail = "other+" + java.util.UUID.randomUUID() + "@example.com";
        var owner = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, ownerEmail, PASSWORD);
        var other = IdentityAuthTestSupport.registerAndLoginMobile(mockMvc, otherEmail, PASSWORD);

        MvcResult created = mockMvc.perform(post("/api/v1/users/me/cards")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Owner Card",
                                  "type":"DEBIT",
                                  "lastFourDigits":"1111",
                                  "expirationDate":"2030-01-01"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String cardId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/users/me/cards/" + cardId)
                        .header("Authorization", "Bearer " + other.accessToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/users/me/cards/" + cardId)
                        .header("Authorization", "Bearer " + other.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Stolen",
                                  "type":"DEBIT",
                                  "lastFourDigits":"1111",
                                  "expirationDate":"2030-01-01"
                                }
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/users/me/cards/" + cardId)
                        .header("Authorization", "Bearer " + other.accessToken()))
                .andExpect(status().isForbidden());
    }
}