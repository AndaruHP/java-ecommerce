package com.andaru.ecommerce.payment.application.port;

import com.andaru.ecommerce.payment.domain.Payment;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {

	Payment save(Payment payment);

	Optional<Payment> findById(UUID id);
}
