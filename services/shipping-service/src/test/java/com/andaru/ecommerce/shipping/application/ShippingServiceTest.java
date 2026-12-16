package com.andaru.ecommerce.shipping.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.andaru.ecommerce.shipping.application.port.ShipmentRepository;
import com.andaru.ecommerce.shipping.domain.Shipment;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;

class ShippingServiceTest {

	@Test
	void ratesScaleWithQuantity() {
		var rates = new ShippingService(new FakeShipments()).rates(2);
		assertEquals(3, rates.size());
		assertEquals(30_000, rates.getFirst().amount());
	}

	@Test
	void createPersistsJneRegQuote() {
		var service = new ShippingService(new FakeShipments());
		var orderId = UUID.randomUUID();

		var shipment = service.create(orderId, "MUG-RED", 2, "JNE", Shipment.Outcome.SUCCESS);

		assertEquals(Shipment.Status.CREATED, shipment.status());
		assertEquals("JNE", shipment.courier());
		assertEquals(30_000, shipment.amount());
		assertEquals(orderId, service.get(shipment.id()).orderId());
	}

	@Test
	void createIsIdempotentPerOrder() {
		var service = new ShippingService(new FakeShipments());
		var orderId = UUID.randomUUID();
		var first = service.create(orderId, "MUG-RED", 1, "JNE", Shipment.Outcome.SUCCESS);
		var second = service.create(orderId, "MUG-RED", 1, "JNE", Shipment.Outcome.SUCCESS);
		assertEquals(first.id(), second.id());
	}

	@Test
	void failureRejectsAndRemembers() {
		var service = new ShippingService(new FakeShipments());
		var orderId = UUID.randomUUID();
		assertThrows(
				ShipmentRejectedException.class,
				() -> service.create(orderId, "MUG-RED", 1, "JNE", Shipment.Outcome.FAILURE));
		assertThrows(
				ShipmentRejectedException.class,
				() -> service.create(orderId, "MUG-RED", 1, "JNE", Shipment.Outcome.SUCCESS));
	}

	@Test
	void unknownCourierIsRejected() {
		var service = new ShippingService(new FakeShipments());
		assertThrows(
				IllegalArgumentException.class,
				() -> service.create(UUID.randomUUID(), "MUG-RED", 1, "POS", Shipment.Outcome.SUCCESS));
	}

	private static final class FakeShipments implements ShipmentRepository {

		private final ConcurrentHashMap<UUID, Shipment> byId = new ConcurrentHashMap<>();
		private final ConcurrentHashMap<UUID, UUID> idByOrder = new ConcurrentHashMap<>();

		@Override
		public Shipment save(Shipment shipment) {
			byId.put(shipment.id(), shipment);
			idByOrder.put(shipment.orderId(), shipment.id());
			return shipment;
		}

		@Override
		public Optional<Shipment> findById(UUID id) {
			return Optional.ofNullable(byId.get(id));
		}

		@Override
		public Optional<Shipment> findByOrderId(UUID orderId) {
			var id = idByOrder.get(orderId);
			return id == null ? Optional.empty() : findById(id);
		}
	}
}
