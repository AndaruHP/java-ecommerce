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
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class GatewayRoutingTest {

	private static final HttpServer CATALOG = startCatalog();

	@Autowired
	WebTestClient http;

	@Autowired
	RouteLocator routes;

	@DynamicPropertySource
	static void catalogUri(DynamicPropertyRegistry registry) {
		registry.add("catalog.uri", () -> "http://127.0.0.1:" + CATALOG.getAddress().getPort());
	}

	@AfterAll
	static void stopCatalog() {
		CATALOG.stop(0);
	}

	@Test
	void yamlRegistersCatalogInventoryAndOrdersRoutes() {
		var ids = routes.getRoutes().map(route -> route.getId()).collectList().block(Duration.ofSeconds(5));
		assertEquals(Set.of("catalog", "inventory", "orders"), new HashSet<>(ids));
	}

	@Test
	void proxiesCatalogProducts() {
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
}
