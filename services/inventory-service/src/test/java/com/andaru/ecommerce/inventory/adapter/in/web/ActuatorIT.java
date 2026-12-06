package com.andaru.ecommerce.inventory.adapter.in.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(
		webEnvironment = WebEnvironment.RANDOM_PORT,
		properties = {"spring.kafka.listener.auto-startup=false", "management.health.kafka.enabled=false"})
@Testcontainers
class ActuatorIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	private final RestClient http;

	ActuatorIT(@Autowired ServletWebServerApplicationContext server) {
		this.http = RestClient.builder()
				.baseUrl("http://127.0.0.1:" + server.getWebServer().getPort())
				.build();
	}

	@Test
	void healthProbesAndPrometheusArePublic() {
		var health = http.get().uri("/actuator/health").retrieve().body(String.class);
		assertTrue(health.contains("\"status\":\"UP\""));
		assertTrue(health.contains("\"db\""));

		var liveness = http.get().uri("/actuator/health/liveness").retrieve().body(String.class);
		assertTrue(liveness.contains("\"status\":\"UP\""));

		var readiness = http.get().uri("/actuator/health/readiness").retrieve().body(String.class);
		assertTrue(readiness.contains("\"status\":\"UP\""));

		var scrape = http.get().uri("/actuator/prometheus").retrieve().body(String.class);
		assertTrue(scrape.contains("jvm_memory_used_bytes"));
		assertTrue(scrape.contains("http_server_requests_seconds"));

		var beans = http.get().uri("/actuator/beans").exchange((request, response) -> response.getStatusCode().value());
		assertEquals(401, beans);
	}
}
