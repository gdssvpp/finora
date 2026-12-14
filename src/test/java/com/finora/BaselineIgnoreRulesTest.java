package com.finora;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class BaselineIgnoreRulesTest {

    @Test
    void gitignoreIgnoresFinoraEnvAndDoesNotIgnoreDocs() throws IOException {
        List<String> rules = Files.readAllLines(Path.of(".gitignore")).stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList();

        assertTrue(rules.contains("finora.env"));
        assertFalse(rules.contains("/docs"));
        assertFalse(rules.contains("docs/"));
        assertFalse(rules.contains("docs"));
    }

    @Test
    void gitCheckIgnoreTreatsFinoraEnvAsIgnoredAndBacklogAsTracked() throws Exception {
        assertEquals(0, checkIgnore("finora.env"), "finora.env must be ignored");
        assertEquals(0, checkIgnore(".env"), ".env is a separate ignore rule and does not cover finora.env");
        assertEquals(1, checkIgnore("docs/backlog/BACKLOG.md"), "docs/backlog/BACKLOG.md must not be ignored");
        assertEquals(1, checkIgnore("finora.env.example"), "the example file must remain commitable");
    }

    private static int checkIgnore(String path) throws Exception {
        Process process = new ProcessBuilder("git", "check-ignore", "-q", "--", path)
                .directory(Path.of(".").toAbsolutePath().toFile())
                .start();
        return process.waitFor();
    }
}
