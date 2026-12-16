package com.andaru.ecommerce.payment.application.port;

import com.andaru.ecommerce.payment.domain.Payment;

public interface OrderWebhook {

	void notify(Payment payment);
}
