package com.andaru.ecommerce.e2e;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class E2ePipelineTest {

    @Test
    void ciStartsBrowseStackWithKafkaAndRedisOff() throws Exception {
        var ci = Files.readString(root(".github/workflows/ci.yml"));
        assertTrue(ci.contains("e2e:"));
        assertTrue(ci.contains("docker compose up -d mongodb keycloak"));
        assertTrue(ci.contains("CATALOG_CACHE_REDIS: \"false\""));
        assertTrue(ci.contains("CATALOG_EVENTS_KAFKA: \"false\""));
        assertTrue(ci.contains("GATEWAY_RATE_LIMIT_REDIS: \"false\""));
        assertTrue(ci.contains("spring-boot:start"));
        assertTrue(ci.contains("-pl e2e test"));
        assertTrue(ci.contains("E2E: \"true\""));
        var gatewayPom = Files.readString(root("services/gateway/pom.xml"));
        assertTrue(gatewayPom.contains("<jmxPort>9002</jmxPort>"));
    }

    @Test
    void catalogImageIsPaketoNonRootPattern() throws Exception {
        var pom = Files.readString(root("services/catalog-service/pom.xml"));
        assertTrue(pom.contains("ghcr.io/andaruhp/java-ecommerce/catalog-service"));
        assertTrue(pom.contains("<BP_JVM_VERSION>25</BP_JVM_VERSION>"));
        assertTrue(pom.contains("<publish>false</publish>"));
        var ci = Files.readString(root(".github/workflows/ci.yml"));
        assertTrue(ci.contains("image-catalog:"));
        assertTrue(ci.contains("spring-boot:build-image"));
        assertTrue(ci.contains("spring-boot.build-image.publish=true"));
    }

    @Test
    void checkoutSuiteExistsButStaysOptIn() throws Exception {
        var checkout = Files.readString(root("e2e/src/test/java/com/andaru/ecommerce/e2e/CheckoutE2ETest.java"));
        assertTrue(checkout.contains("E2E_CHECKOUT"));
        assertTrue(checkout.contains("/api/1.0/cart"));
        assertTrue(checkout.contains("/api/1.0/orders"));
        var browse = Files.readString(root("e2e/src/test/java/com/andaru/ecommerce/e2e/BrowseE2ETest.java"));
        assertTrue(browse.contains("E2E"));
        assertTrue(browse.contains("/api/1.0/products"));
    }

    private static Path root(String relative) {
        var fromModule = Path.of("..").resolve(relative);
        if (Files.exists(fromModule)) {
            return fromModule;
        }
        return Path.of(relative);
    }
}
