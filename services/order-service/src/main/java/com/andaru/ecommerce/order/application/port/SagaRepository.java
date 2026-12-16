package com.andaru.ecommerce.order.application.port;

import com.andaru.ecommerce.order.domain.Saga;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SagaRepository {

	Saga save(Saga saga);

	Optional<Saga> findByOrderId(UUID orderId);

	List<Saga> findExpired(Instant now);
}
