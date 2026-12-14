package com.finora.shared.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.finora.BaselineSpringBootTest;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import com.finora.shared.api.error.GlobalExceptionHandler;
import com.finora.support.ContractProbeController;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
@Import(ContractProbeController.class)
class ApiErrorContractTest {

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
    @WithMockUser
    void validationErrorIncludesFieldAndCorrelationId() throws Exception {
        mockMvc.perform(post("/api/v1/_contract-probes/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
                        .header("X-Correlation-Id", "corr-validation-test"))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("X-Correlation-Id", "corr-validation-test"))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.correlationId").value("corr-validation-test"))
                .andExpect(jsonPath("$.fields[0].field").value("name"));
    }

    @Test
    void unauthenticatedReturnsStandardShape() throws Exception {
        mockMvc.perform(get("/api/v1/_contract-probes/not-found"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andExpect(jsonPath("$.correlationId").exists());
    }

    @Test
    @WithMockUser(roles = "USER")
    void forbiddenReturnsStandardShape() throws Exception {
        mockMvc.perform(get("/api/v1/_contract-probes/forbidden"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    @WithMockUser
    void notFoundReturnsStandardShape() throws Exception {
        mockMvc.perform(get("/api/v1/_contract-probes/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    @WithMockUser
    void conflictReturnsStandardShape() throws Exception {
        mockMvc.perform(get("/api/v1/_contract-probes/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    @Test
    @WithMockUser
    void internalErrorDoesNotLeakInternals() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/_contract-probes/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andReturn();
        String body = result.getResponse().getContentAsString();
        assertThat(body).doesNotContain("sensitive internal path");
        assertThat(body).doesNotContain("C:\\secret");
        assertThat(body).doesNotContain("stack");
    }

    @Test
    @WithMockUser
    void unsafeCorrelationIdHeaderIsReplaced() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/_contract-probes/not-found")
                        .header("X-Correlation-Id", "unsafe\ninjected"))
                .andExpect(status().isNotFound())
                .andReturn();
        String responseId = result.getResponse().getHeader("X-Correlation-Id");
        assertThat(responseId).matches("[A-Za-z0-9._-]{1,64}");
        assertThat(responseId).isNotEqualTo("unsafe\ninjected");
    }

    @Test
    @WithMockUser
    void internalErrorLogsSafeMetadataOnly() throws Exception {
        Logger logger = (Logger) LoggerFactory.getLogger(GlobalExceptionHandler.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            mockMvc.perform(get("/api/v1/_contract-probes/boom"))
                    .andExpect(status().isInternalServerError());

            assertThat(appender.list).isNotEmpty();
            for (ILoggingEvent event : appender.list) {
                assertThat(event.getThrowableProxy()).isNull();
                assertThat(event.getFormattedMessage()).doesNotContain("C:\\secret");
                assertThat(event.getFormattedMessage()).doesNotContain("sensitive internal path");
                assertThat(event.getFormattedMessage()).doesNotContain("\tat ");
            }
        } finally {
            logger.detachAppender(appender);
        }
    }

    @Test
    @WithMockUser
    void unknownRouteUsesStandardShape() throws Exception {
        mockMvc.perform(get("/api/v1/unknown-route-for-tests"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.correlationId").exists());
    }
}