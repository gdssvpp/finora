package com.finora.shared.openapi;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class OpenApiMoneyContractTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void moneyFieldIsDocumentedAsExactDecimalString() throws Exception {
        String json = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertTrue(json.contains("MoneyContractSample"));
        assertTrue(json.contains("sampleAmount"));
        assertTrue(json.contains("\"type\":\"string\"") || json.contains("\"type\" : \"string\""));
        assertTrue(json.toLowerCase().contains("decimal"));
        int sampleIndex = json.indexOf("sampleAmount");
        assertTrue(sampleIndex > 0);
        String snippet = json.substring(sampleIndex, Math.min(sampleIndex + 400, json.length()));
        assertFalse(snippet.contains("\"type\":\"number\""));
    }
}