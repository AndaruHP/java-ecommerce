package com.andaru.ecommerce.order.adapter.out.persistence;

import com.andaru.ecommerce.order.domain.Saga;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sagas")
class SagaEntity {

	@Id
	@Column(name = "order_id", nullable = false)
	private UUID orderId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private Saga.Status status;

	@Enumerated(EnumType.STRING)
	@Column(name = "last_step", nullable = false, length = 32)
	private Saga.Step lastStep;

	@Version
	@Column(nullable = false)
	private long version;

	@Column(name = "started_at", nullable = false)
	private Instant startedAt;

	@Column(name = "deadline_at", nullable = false)
	private Instant deadlineAt;

	protected SagaEntity() {}

	static SagaEntity from(Saga saga) {
		var entity = new SagaEntity();
		entity.orderId = saga.orderId();
		entity.replace(saga);
		return entity;
	}

	void replace(Saga saga) {
		this.status = saga.status();
		this.lastStep = saga.lastStep();
		this.startedAt = saga.startedAt();
		this.deadlineAt = saga.deadlineAt();
	}

	Saga toDomain() {
		return new Saga(orderId, status, lastStep, version, startedAt, deadlineAt);
	}
}
