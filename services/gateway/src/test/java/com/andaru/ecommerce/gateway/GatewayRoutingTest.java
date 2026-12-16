package com.andaru.ecommerce.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "gateway.rate-limit.redis=false",
            "spring.cloud.gateway.server.webflux.redis.enabled=false",
            "spring.autoconfigure.exclude="
                    + "org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration,"
                    + "org.springframework.boot.data.redis.autoconfigure.DataRedisReactiveAutoConfiguration,"
                    + "org.springframework.boot.data.redis.autoconfigure.DataRedisRepositoriesAutoConfiguration,"
                    + "org.springframework.boot.data.redis.autoconfigure.health.DataRedisHealthContributorAutoConfiguration"
        })
@AutoConfigureWebTestClient(timeout = "15s")
@Import(GatewayRoutingTest.TestJwt.class)
class GatewayRoutingTest {

    private static final HttpServer CATALOG = startCatalog();

    @Autowired
    WebTestClient http;

    @Autowired
    RouteLocator routes;

    @DynamicPropertySource
    static void catalogUri(DynamicPropertyRegistry registry) {
        registry.add(
                "catalog.uri", () -> "http://127.0.0.1:" + CATALOG.getAddress().getPort());
    }

    @AfterAll
    static void stopCatalog() {
        CATALOG.stop(0);
    }

    @Test
    void yamlRegistersCatalogInventoryOrdersAndIdentityRoutes() {
        var ids = routes.getRoutes().map(route -> route.getId()).collectList().block(Duration.ofSeconds(5));
        assertEquals(
                Set.of(
                        "catalog",
                        "inventory",
                        "orders",
                        "identity",
                        "cart",
                        "reviews",
                        "search",
                        "recommendations",
                        "admin",
                        "shipping",
                        "notifications"),
                new HashSet<>(ids));
    }

    @Test
    void proxiesCatalogProductsWithoutToken() {
        http.get()
                .uri("/api/1.0/products/MUG-RED")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(String.class)
                .isEqualTo("{\"sku\":\"MUG-RED\"}");
    }

    @Test
    void corsPreflightAllowsLocalFrontend() {
        http.options()
                .uri("/api/1.0/products/MUG-RED")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .valueEquals("Access-Control-Allow-Origin", "http://localhost:3000");
    }

    @Test
    void placeOrderWithoutTokenIsUnauthorized() {
        http.post()
                .uri("/api/1.0/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"sku\":\"MUG-RED\",\"quantity\":1}")
                .exchange()
                .expectStatus()
                .isUnauthorized();
    }

    @Test
    void meWithoutTokenIsUnauthorized() {
        http.get().uri("/api/1.0/me").exchange().expectStatus().isUnauthorized();
    }

    @Test
    void cartWithoutTokenIsUnauthorized() {
        http.get().uri("/api/1.0/cart").exchange().expectStatus().isUnauthorized();
    }

    @Test
    void adminWithoutTokenIsUnauthorized() {
        http.get().uri("/api/1.0/admin/payouts").exchange().expectStatus().isUnauthorized();
    }

    @Test
    void actuatorHealthIsPublic() {
        http.get().uri("/actuator/health").exchange().expectStatus().isOk();
    }

    @Test
    void storefrontIndexIsPublicHtml() {
        http.get()
                .uri("/")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .contentTypeCompatibleWith(MediaType.TEXT_HTML);
    }

    @Test
    void storefrontAssetsAndPagesArePublic() {
        http.get().uri("/js/app.js").exchange().expectStatus().isOk();
        http.get().uri("/css/app.css").exchange().expectStatus().isOk();
        http.get()
                .uri("/account.html")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .contentTypeCompatibleWith(MediaType.TEXT_HTML);
        http.get().uri("/no-such-page.html").exchange().expectStatus().isNotFound();
    }

    private static HttpServer startCatalog() {
        try {
            var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/api/1.0/products", exchange -> {
                var body = "{\"sku\":\"MUG-RED\"}".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                try (var out = exchange.getResponseBody()) {
                    out.write(body);
                }
            });
            server.start();
            return server;
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @TestConfiguration
    static class TestJwt {
        @Bean
        ReactiveJwtDecoder reactiveJwtDecoder() {
            return token -> Mono.just(Jwt.withTokenValue(token)
                    .header("alg", "none")
                    .claim("sub", "test")
                    .build());
        }
    }
}
