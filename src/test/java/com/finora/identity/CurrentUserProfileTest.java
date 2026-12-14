package com.finora.identity;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import com.finora.shared.api.correlation.CorrelationIdFilter;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.util.TimeZone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class CurrentUserProfileTest {

    private static final String PASSWORD = "Secret1!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CorrelationIdFilter correlationIdFilter;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @Autowired
    private jakarta.persistence.EntityManager entityManager;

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
    void profileRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/users/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void userReadsAndUpdatesOwnProfile() throws Exception {
        String email = "profile+" + java.util.UUID.randomUUID() + "@example.com";
        String token = registerAndLogin(email);

        mockMvc.perform(get("/api/v1/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mockMvc.perform(patch("/api/v1/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"New Name","email":"%s","birthDate":"2010-01-15"}
                                """
                                        .formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"))
                .andExpect(jsonPath("$.birthDate").value("2010-01-15"));
    }

    @Test
    void patchTrimsEmailBeforeValidation() throws Exception {
        String email = "trim-profile+" + java.util.UUID.randomUUID() + "@example.com";
        String token = registerAndLogin(email);

        mockMvc.perform(patch("/api/v1/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"  Trimmed  ","email":"  %s  "}
                                """
                                        .formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Trimmed"))
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void patchWithoutBirthDateLeavesStoredBirthDateUntouched() throws Exception {
        String email = "omit-birth+" + java.util.UUID.randomUUID() + "@example.com";
        String token = registerAndLogin(email);

        mockMvc.perform(patch("/api/v1/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"User","email":"%s","birthDate":"2010-01-15"}
                                """
                                        .formatted(email)))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"Renamed","email":"%s"}
                                """
                                        .formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.birthDate").value("2010-01-15"));
    }

    @Test
    void patchIgnoresForbiddenFieldsAndKeepsPasswordWorking() throws Exception {
        String email = "forbidden+" + java.util.UUID.randomUUID() + "@example.com";
        String token = registerAndLogin(email);

        String originalId = JsonPath.read(
                mockMvc.perform(get("/api/v1/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString(),
                "$.id");

        String attackerId = "00000000-0000-4000-8000-000000000099";
        mockMvc.perform(patch("/api/v1/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "name":"Allowed Name",
                                  "email":"%s",
                                  "birthDate":"2010-01-15",
                                  "id":"%s",
                                  "password":"Hacked9!!",
                                  "passwordHash":"fake-hash",
                                  "timezone":"Europe/London"
                                }
                                """
                                        .formatted(email, attackerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Allowed Name"))
                .andExpect(jsonPath("$.birthDate").value("2010-01-15"))
                .andExpect(jsonPath("$.id").value(originalId))
                .andExpect(jsonPath("$.timezone").doesNotExist());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"email":"%s","password":"%s"}
                                """
                                        .formatted(email, PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void birthDateCalendarDateUnchangedAcrossJvmTimezones() throws Exception {
        String email = "tz-birth+" + java.util.UUID.randomUUID() + "@example.com";
        String token = registerAndLogin(email);
        String birthDate = "1990-06-20";

        mockMvc.perform(patch("/api/v1/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"TZ User","email":"%s","birthDate":"%s"}
                                """
                                        .formatted(email, birthDate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.birthDate").value(birthDate));

        String storedDate = jdbcTemplate.queryForObject(
                "SELECT CAST(birth_date AS VARCHAR) FROM app_user WHERE email_normalized = ?",
                String.class,
                EmailNormalizer.normalize(email));
        assertThat(storedDate).isEqualTo(birthDate);

        TimeZone previous = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"));
            entityManager.clear();
            assertThat(jdbcTemplate.queryForObject(
                            "SELECT CAST(birth_date AS VARCHAR) FROM app_user WHERE email_normalized = ?",
                            String.class,
                            EmailNormalizer.normalize(email)))
                    .isEqualTo(birthDate);
            UserAccount reloaded = userAccountRepository
                    .findByEmailNormalized(EmailNormalizer.normalize(email))
                    .orElseThrow();
            assertThat(reloaded.getBirthDate()).isEqualTo(LocalDate.parse(birthDate));
            mockMvc.perform(get("/api/v1/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.birthDate").value(birthDate));
        } finally {
            TimeZone.setDefault(previous);
        }
    }

    @Test
    void otherUserIdRouteIsNotExposed() throws Exception {
        String email = "route+" + java.util.UUID.randomUUID() + "@example.com";
        String token = registerAndLogin(email);

        mockMvc.perform(get("/api/v1/users/00000000-0000-4000-8000-000000000099")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    private String registerAndLogin(String email) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"Profile User","email":"%s","password":"%s"}
                                """
                                        .formatted(email, PASSWORD)))
                .andExpect(status().isCreated());

        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"email":"%s","password":"%s"}
                                """
                                        .formatted(email, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");
    }
}