package com.finora;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class CommittedConfigurationTest {

    private static final Path APPLICATION_YML = Path.of("src/main/resources/application.yml");
    private static final Path APPLICATION_PROPERTIES = Path.of("src/main/resources/application.properties");
    private static final Path POM = Path.of("pom.xml");
    private static final Path ENV_EXAMPLE = Path.of("finora.env.example");

    @Test
    void committedConfigUsesPlaceholdersAndDoesNotContainSecrets() throws IOException {
        String yaml = Files.readString(APPLICATION_YML);

        assertTrue(yaml.contains("${FINORA_DATASOURCE_URL}"));
        assertTrue(yaml.contains("${FINORA_DATASOURCE_USERNAME}"));
        assertTrue(yaml.contains("${FINORA_DATASOURCE_PASSWORD}"));
        assertFalse(Files.exists(APPLICATION_PROPERTIES));
        assertFalse(containsLiteralCredential(yaml));
    }

    @Test
    void hibernateDoesNotOwnTheSchemaAndInstantsUseUtc() throws IOException {
        String yaml = Files.readString(APPLICATION_YML);

        assertTrue(yaml.contains("ddl-auto: none"));
        assertFalse(yaml.contains("ddl-auto: update"));
        assertFalse(yaml.contains("ddl-auto: create"));
        assertFalse(yaml.contains("create-drop"));
        assertTrue(yaml.contains("time_zone: UTC"));
        assertFalse(yaml.contains("America/Sao_Paulo"));
        assertFalse(yaml.contains("serverTimezone"));
    }

    @Test
    void pomIncludesRequiredCapabilitiesAndKeepsSpringBoot420() throws IOException {
        String pom = Files.readString(POM);

        assertTrue(pom.contains("spring-boot-starter-validation"));
        assertTrue(pom.contains("spring-boot-starter-actuator"));
        assertTrue(pom.contains("spring-boot-starter-flyway"));
        assertTrue(pom.contains("springdoc-openapi-starter-webmvc-ui"));
        assertTrue(pom.contains("<version>4.2.0</version>"));
    }

    @Test
    void envExampleContainsPlaceholdersOnly() throws IOException {
        String example = Files.readString(ENV_EXAMPLE);

        assertTrue(example.contains("FINORA_DATASOURCE_URL="));
        assertTrue(example.contains("your-db-user"));
        assertTrue(example.contains("your-db-password"));
        assertTrue(example.contains("serverTimezone=UTC"));
        assertTrue(example.contains("characterEncoding=UTF-8"));
        assertTrue(example.contains("utf8mb4"));
        assertTrue(example.contains("FINORA_JWT_SECRET="));
        assertTrue(example.contains("FINORA_JWT_ISSUER="));
        assertTrue(example.contains("FINORA_JWT_AUDIENCE="));
        assertTrue(example.contains("Localhost-only"));
        assertFalse(activeLineContains(example, "allowPublicKeyRetrieval=true"));
        assertFalse(activeLineContains(example, "useSSL=false"));
        assertFalse(example.contains("America/Sao_Paulo"));
        assertFalse(containsLiteralCredential(example));
    }

    private static boolean activeLineContains(String text, String fragment) {
        return text.lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .anyMatch(line -> line.contains(fragment));
    }

    private static boolean containsLiteralCredential(String text) {
        return text.lines()
                .map(String::trim)
                .filter(line -> !line.startsWith("#"))
                .anyMatch(line -> line.matches("(?i).*(password|username)\\s*[:=]\\s*(?!\\$\\{FINORA_)(?!your-db-)\\S+.*"));
    }
}
