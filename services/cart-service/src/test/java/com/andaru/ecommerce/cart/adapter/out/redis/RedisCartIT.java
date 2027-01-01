package com.andaru.ecommerce.cart.adapter.out.redis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.andaru.ecommerce.cart.application.port.CatalogClient;
import com.andaru.ecommerce.cart.application.port.CartRepository;
import com.andaru.ecommerce.cart.domain.Cart;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@Testcontainers
class RedisCartIT {

	@Container
	@ServiceConnection(name = "redis")
	static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7.4-alpine"))
			.withExposedPorts(6379)
			.waitingFor(org.testcontainers.containers.wait.strategy.Wait.forListeningPort());

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@Autowired
	CartRepository carts;

	@Autowired
	StringRedisTemplate redisTemplate;

	@MockitoBean
	CatalogClient catalog;

	@MockitoBean
	JwtDecoder jwtDecoder;

	@Test
	void saveThenFindRoundTripsItems() {
		var stored = Cart.empty("sub-alice").add("MUG-RED", 2, "sub-bob");
		carts.save(stored);
		var found = carts.find("sub-alice");
		assertEquals("sub-bob", found.sellerId());
		assertEquals("MUG-RED", found.items().getFirst().sku());
		assertEquals(2, found.items().getFirst().quantity());
	}

	@Test
	void missingKeyIsAnEmptyCart() {
		var found = carts.find("nobody");
		assertTrue(found.items().isEmpty());
	}

	@Test
	void expiredRedisKeyIsReloadedFromTheTable() {
		var stored = Cart.empty("sub-alice").add("MUG-RED", 2, "sub-bob", "75000.00", "IDR");
		carts.save(stored);
		redisTemplate.delete("cart:sub-alice");

		var found = carts.find("sub-alice");

		assertEquals("sub-bob", found.sellerId());
		assertEquals("75000.00", found.items().getFirst().unitAmount());
		assertEquals(2, found.items().getFirst().quantity());
		assertTrue(Boolean.TRUE.equals(redisTemplate.hasKey("cart:sub-alice")));
	}
}
