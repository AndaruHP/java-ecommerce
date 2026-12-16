package com.andaru.ecommerce.order.adapter.out.persistence;

import com.andaru.ecommerce.order.application.port.SagaRepository;
import com.andaru.ecommerce.order.domain.Saga;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaSagaRepository implements SagaRepository {

	private final SpringDataSagaRepository spring;

	JpaSagaRepository(SpringDataSagaRepository spring) {
		this.spring = spring;
	}

	@Override
	public Saga save(Saga saga) {
		var entity = spring.findById(saga.orderId()).orElseGet(() -> SagaEntity.from(saga));
		entity.replace(saga);
		return spring.save(entity).toDomain();
	}

	@Override
	public Optional<Saga> findByOrderId(UUID orderId) {
		return spring.findById(orderId).map(SagaEntity::toDomain);
	}

	@Override
	public List<Saga> findExpired(Instant now) {
		return spring.findExpired(Saga.Status.RUNNING, now).stream().map(SagaEntity::toDomain).toList();
	}
}
