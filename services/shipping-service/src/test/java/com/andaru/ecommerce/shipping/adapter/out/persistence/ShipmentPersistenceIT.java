package com.andaru.ecommerce.shipping.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.andaru.ecommerce.shipping.application.ShippingService;
import com.andaru.ecommerce.shipping.domain.Shipment;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
class ShipmentPersistenceIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@MockitoBean
	JwtDecoder jwtDecoder;

	@Autowired
	ShippingService shipping;

	@Test
	void createdShipmentCanBeReadBackById() {
		var orderId = UUID.randomUUID();
		var created = shipping.create(orderId, "MUG-RED", 1, "JNE", Shipment.Outcome.SUCCESS);
		var loaded = shipping.get(created.id());
		assertEquals(orderId, loaded.orderId());
		assertEquals(Shipment.Status.CREATED, loaded.status());
		assertEquals(created.id(), shipping.create(orderId, "MUG-RED", 1, "JNE", Shipment.Outcome.SUCCESS).id());
	}
}
