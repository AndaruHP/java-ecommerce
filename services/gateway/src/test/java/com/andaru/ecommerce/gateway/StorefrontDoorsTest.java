package com.andaru.ecommerce.gateway;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class StorefrontDoorsTest {

    @Test
    void keycloakStorefrontRedirectsToGateway() throws Exception {
        var realm = Files.readString(root("deploy/keycloak/marketplace-realm.json"));
        assertTrue(realm.contains("http://localhost:8080"));
        assertTrue(realm.contains("pkce.code.challenge.method"));
        assertTrue(realm.contains("post.logout.redirect.uris"));
    }

    @Test
    void gatewayYamlHasShippingNotificationsAndSameOriginCors() throws Exception {
        var yaml = Files.readString(root("services/gateway/src/main/resources/application.yml"));
        assertTrue(yaml.contains("id: shipping"));
        assertTrue(yaml.contains("id: notifications"));
        assertTrue(yaml.contains("http://localhost:8080"));
        assertTrue(yaml.contains("/api/1.0/shipping"));
    }

    private static Path root(String relative) {
        var fromModule = Path.of("..", "..").resolve(relative);
        if (Files.exists(fromModule)) {
            return fromModule;
        }
        return Path.of(relative);
    }
}
