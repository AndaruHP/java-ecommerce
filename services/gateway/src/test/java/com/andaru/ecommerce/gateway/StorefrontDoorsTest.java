package com.andaru.ecommerce.gateway;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class StorefrontDoorsTest {

    @Test
    void keycloakAllowsTheSeparateFrontendOrigin() throws Exception {
        var realm = Files.readString(root("deploy/keycloak/marketplace-realm.json"));
        assertTrue(realm.contains("http://localhost:3000"));
        assertTrue(realm.contains("pkce.code.challenge.method"));
        assertTrue(realm.contains("post.logout.redirect.uris"));
        assertTrue(realm.contains("\"registrationAllowed\": true"));
        assertTrue(realm.contains("\"customer\""));
    }

    @Test
    void gatewayDoesNotCopyAFrontend() throws Exception {
        var pom = Files.readString(root("services/gateway/pom.xml"));
        assertFalse(pom.contains("../../frontend"));
        assertFalse(Files.exists(root("frontend/index.html")));
        assertFalse(Files.exists(root("services/gateway/src/main/java/com/andaru/ecommerce/gateway/StorefrontRoutes.java")));
    }

    @Test
    void gatewayYamlHasShippingNotificationsAndFrontendCors() throws Exception {
        var yaml = Files.readString(root("services/gateway/src/main/resources/application.yml"));
        assertTrue(yaml.contains("id: shipping"));
        assertTrue(yaml.contains("id: notifications"));
        assertTrue(yaml.contains("http://localhost:3000"));
        assertTrue(yaml.contains("/api/1.0/shipping"));
    }

    private static Path root(String relative) {
        var fromModule = Path.of("..", "..").resolve(relative);
        if (Files.exists(fromModule) || Files.exists(fromModule.getParent())) {
            return fromModule;
        }
        return Path.of(relative);
    }
}
