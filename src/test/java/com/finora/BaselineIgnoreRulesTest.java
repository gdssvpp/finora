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
    void gitignoreIgnoresFinoraEnvAndDocs() throws IOException {
        List<String> rules = Files.readAllLines(Path.of(".gitignore")).stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList();

        assertTrue(rules.contains("finora.env"));
        assertTrue(rules.contains("finora.env.example"));
        assertTrue(rules.contains("/docs/") || rules.contains("/docs"));
        assertTrue(rules.contains("/scripts/") || rules.contains("/scripts"));
    }

    @Test
    void gitCheckIgnoreTreatsFinoraEnvAndDocsAsIgnored() throws Exception {
        assertEquals(0, checkIgnore("finora.env"), "finora.env must be ignored");
        assertEquals(0, checkIgnore("finora.env.example"), "finora.env.example must stay out of the remote repository");
        assertEquals(0, checkIgnore(".env"), ".env is a separate ignore rule and does not cover finora.env");
        assertEquals(0, checkIgnore("docs/backlog/BACKLOG.md"), "docs/ must stay local and out of the remote repository");
        assertEquals(
                0,
                checkIgnore("scripts/bootstrap-local-workspace.ps1"),
                "scripts/ must stay local and out of the remote repository");
    }

    private static int checkIgnore(String path) throws Exception {
        Process process = new ProcessBuilder("git", "check-ignore", "-q", "--", path)
                .directory(Path.of(".").toAbsolutePath().toFile())
                .start();
        return process.waitFor();
    }
}
