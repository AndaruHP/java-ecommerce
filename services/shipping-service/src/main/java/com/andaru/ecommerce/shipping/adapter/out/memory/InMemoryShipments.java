package com.andaru.ecommerce.shipping.adapter.out.memory;

import com.andaru.ecommerce.shipping.application.port.ShipmentRepository;
import com.andaru.ecommerce.shipping.domain.Shipment;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryShipments implements ShipmentRepository {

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
