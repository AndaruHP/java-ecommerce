package com.andaru.ecommerce.notification.application.port;

import com.andaru.ecommerce.notification.domain.Delivery;
import java.util.Optional;
import java.util.UUID;

public interface DeliveryLog {

	Optional<Delivery> findByOrderId(UUID orderId);

	Delivery save(Delivery delivery);
}
