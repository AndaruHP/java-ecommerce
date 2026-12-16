package com.andaru.ecommerce.gateway;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class QualityPluginsTest {

    @Test
    void parentPinsSpotlessSpotbugsAndErrorProne() throws Exception {
        var pom = Files.readString(root("pom.xml"));
        assertTrue(pom.contains("spotless-maven-plugin"));
        assertTrue(pom.contains("spotbugs-maven-plugin"));
        assertTrue(pom.contains("<id>errorprone</id>"));
        assertTrue(pom.contains("error_prone_core"));
    }

    @Test
    void ciRunsStaticAnalysisAndSonarIsDocumented() throws Exception {
        var ci = Files.readString(root(".github/workflows/ci.yml"));
        assertTrue(ci.contains("quality:"));
        assertTrue(ci.contains("spotless:check"));
        assertTrue(ci.contains("spotbugs:check"));
        var sonar = Files.readString(root("sonar-project.properties"));
        assertTrue(sonar.contains("sonar.projectKey"));
        assertTrue(sonar.contains("sonarcloud.io"));
    }

    private static Path root(String relative) {
        var fromModule = Path.of("..", "..").resolve(relative);
        if (Files.exists(fromModule)) {
            return fromModule;
        }
        return Path.of(relative);
    }
}
