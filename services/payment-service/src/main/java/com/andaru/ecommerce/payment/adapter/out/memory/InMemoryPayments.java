package com.andaru.ecommerce.payment.adapter.out.memory;

import com.andaru.ecommerce.payment.application.port.PaymentRepository;
import com.andaru.ecommerce.payment.domain.Payment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryPayments implements PaymentRepository {

	private final ConcurrentHashMap<UUID, Payment> byId = new ConcurrentHashMap<>();

	@Override
	public Payment save(Payment payment) {
		byId.put(payment.id(), payment);
		return payment;
	}

	@Override
	public Optional<Payment> findById(UUID id) {
		return Optional.ofNullable(byId.get(id));
	}

	@Override
	public List<Payment> findAll() {
		return List.copyOf(byId.values());
	}
}
