package com.finora;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
    void envExampleFileIsNotTrackedInGit() throws Exception {
        assertEquals(
                0,
                checkIgnore("finora.env.example"),
                "finora.env.example must be gitignored; keep a local copy for chat and copy from docs/technical/finora.env.template");
        assertEquals(
                1,
                trackedByGit("finora.env.example"),
                "finora.env.example must never be committed");
    }

    private static int checkIgnore(String path) throws Exception {
        Process process = new ProcessBuilder("git", "check-ignore", "-q", "--", path)
                .directory(Path.of(".").toAbsolutePath().toFile())
                .start();
        return process.waitFor();
    }

    private static int trackedByGit(String path) throws Exception {
        Process process = new ProcessBuilder("git", "ls-files", "--error-unmatch", path)
                .directory(Path.of(".").toAbsolutePath().toFile())
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
        return process.waitFor();
    }

    private static boolean containsLiteralCredential(String text) {
        return text.lines()
                .map(String::trim)
                .filter(line -> !line.startsWith("#"))
                .anyMatch(line -> line.matches("(?i).*(password|username)\\s*[:=]\\s*(?!\\$\\{FINORA_)(?!your-db-)\\S+.*"));
    }
}
