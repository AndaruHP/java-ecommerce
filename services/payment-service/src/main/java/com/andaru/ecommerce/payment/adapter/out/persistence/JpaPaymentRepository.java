package com.andaru.ecommerce.payment.adapter.out.persistence;

import com.andaru.ecommerce.payment.application.port.PaymentRepository;
import com.andaru.ecommerce.payment.domain.Payment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaPaymentRepository implements PaymentRepository {

	private final SpringDataPaymentRepository spring;

	JpaPaymentRepository(SpringDataPaymentRepository spring) {
		this.spring = spring;
	}

	@Override
	public Payment save(Payment payment) {
		var entity = spring.findById(payment.id()).orElseGet(() -> PaymentEntity.from(payment));
		entity.replace(payment);
		return spring.save(entity).toDomain();
	}

	@Override
	public Optional<Payment> findById(UUID id) {
		return spring.findById(id).map(PaymentEntity::toDomain);
	}

	@Override
	public List<Payment> findAll() {
		return spring.findAll().stream().map(PaymentEntity::toDomain).toList();
	}
}
