package com.andaru.ecommerce.gateway;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class SecurityScanningTest {

    @Test
    void gitleaksAllowlistsLocalDemoSecrets() throws Exception {
        var config = Files.readString(root(".gitleaks.toml"));
        assertTrue(config.contains("[allowlist]"));
        assertTrue(config.contains("compose\\.yaml$"));
        assertTrue(config.contains("application\\.yml$"));
        assertTrue(config.contains("deploy[/\\\\]keycloak[/\\\\]"));
    }

    @Test
    void ciRunsGitleaksAndTrivyAsReportNotGate() throws Exception {
        var ci = Files.readString(root(".github/workflows/ci.yml"));
        assertTrue(ci.contains("security:"));
        assertTrue(ci.contains("gitleaks"));
        assertTrue(ci.contains("--no-git"));
        assertTrue(ci.contains("trivy-action@v0.36.0"));
        assertTrue(ci.contains("exit-code: \"0\""));
    }

    @Test
    void dependabotAndOwaspProfileArePinned() throws Exception {
        var dependabot = Files.readString(root(".github/dependabot.yml"));
        assertTrue(dependabot.contains("package-ecosystem: maven"));
        assertTrue(dependabot.contains("package-ecosystem: github-actions"));
        var pom = Files.readString(root("pom.xml"));
        assertTrue(pom.contains("<id>owasp</id>"));
        assertTrue(pom.contains("dependency-check-maven"));
        assertTrue(pom.contains("<failBuildOnCVSS>11</failBuildOnCVSS>"));
    }

    private static Path root(String relative) {
        var fromModule = Path.of("..", "..").resolve(relative);
        if (Files.exists(fromModule)) {
            return fromModule;
        }
        return Path.of(relative);
    }
}
