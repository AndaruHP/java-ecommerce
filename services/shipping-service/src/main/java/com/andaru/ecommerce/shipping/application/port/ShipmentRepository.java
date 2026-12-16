package com.andaru.ecommerce.shipping.application.port;

import com.andaru.ecommerce.shipping.domain.Shipment;
import java.util.Optional;
import java.util.UUID;

public interface ShipmentRepository {

	Shipment save(Shipment shipment);

	Optional<Shipment> findById(UUID id);

	Optional<Shipment> findByOrderId(UUID orderId);
}
