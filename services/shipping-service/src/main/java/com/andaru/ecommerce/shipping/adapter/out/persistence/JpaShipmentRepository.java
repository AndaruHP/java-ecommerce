package com.andaru.ecommerce.shipping.adapter.out.persistence;

import com.andaru.ecommerce.shipping.application.port.ShipmentRepository;
import com.andaru.ecommerce.shipping.domain.Shipment;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaShipmentRepository implements ShipmentRepository {

	private final SpringDataShipmentRepository spring;

	JpaShipmentRepository(SpringDataShipmentRepository spring) {
		this.spring = spring;
	}

	@Override
	public Shipment save(Shipment shipment) {
		return spring.save(ShipmentEntity.from(shipment)).toDomain();
	}

	@Override
	public Optional<Shipment> findById(UUID id) {
		return spring.findById(id).map(ShipmentEntity::toDomain);
	}

	@Override
	public Optional<Shipment> findByOrderId(UUID orderId) {
		return spring.findByOrderId(orderId).map(ShipmentEntity::toDomain);
	}
}
