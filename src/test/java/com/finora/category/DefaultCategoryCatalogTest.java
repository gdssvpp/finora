package com.finora.category;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finora.BaselineSpringBootTest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.finora.identity.support.TestJwtFactory;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@BaselineSpringBootTest
class DefaultCategoryCatalogTest {

    private static final List<String> EXPECTED_DEFAULTS = List.of(
            "Moradia",
            "Alimentação",
            "Transporte",
            "Saúde",
            "Educação",
            "Lazer",
            "Contas e serviços",
            "Compras",
            "Cuidados pessoais",
            "Outros",
            "Veículo");

    @Autowired
    private CategoryCatalogService catalogService;

    @Autowired
    private GlobalCategoryRepository globalCategoryRepository;

    @Autowired
    private WebApplicationContext context;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private TestJwtFactory testJwtFactory;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void flywaySeedsElevenDefaultsInOrder() {
        List<GlobalCategory> defaults = catalogService.listDefaultsForManualEntry();
        assertEquals(11, defaults.size());
        assertThat(defaults.stream().map(GlobalCategory::getName).toList()).containsExactlyElementsOf(EXPECTED_DEFAULTS);
    }

    @Test
    void manualListExcludesSemCategoria() {
        assertThat(catalogService.listDefaultsForManualEntry().stream().map(GlobalCategory::getName))
                .doesNotContain("Sem Categoria");
        assertEquals("Sem Categoria", catalogService.requireImportFallbackCategory().getName());
    }

    @Test
    void customSlotsStayAtTwentyWhenOnlyDefaultsExist() {
        assertEquals(20, catalogService.remainingCustomCategorySlots(0));
    }

    @Test
    @Transactional
    void mutationThroughPersistenceIsRejected() {
        UUID anyId = globalCategoryRepository.findAll().getFirst().getId();
        GlobalCategory managed = entityManager.find(GlobalCategory.class, anyId);
        assertThrows(GlobalCategoryMutationForbiddenException.class, () -> entityManager.remove(managed));
    }

    @Test
    void apiRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void apiListsDefaultsForAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, testJwtFactory.bearerTokenForUser(UUID.randomUUID())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.remainingCustomCategorySlots").value(20))
                .andExpect(jsonPath("$.defaults.length()").value(11))
                .andExpect(jsonPath("$.defaults[0].name").value("Moradia"))
                .andExpect(jsonPath("$.defaults[10].name").value("Veículo"));
    }
}