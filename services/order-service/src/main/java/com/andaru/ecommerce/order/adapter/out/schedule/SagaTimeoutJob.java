package com.andaru.ecommerce.order.adapter.out.schedule;

import com.andaru.ecommerce.order.application.OrderService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class SagaTimeoutJob {

	private final OrderService orders;

	SagaTimeoutJob(OrderService orders) {
		this.orders = orders;
	}

	@Scheduled(fixedDelayString = "${saga.poll-delay-ms:1000}", initialDelayString = "${saga.poll-delay-ms:1000}")
	void expireDue() {
		orders.expireDue();
	}
}
