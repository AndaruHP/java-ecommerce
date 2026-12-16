package com.andaru.ecommerce.payment.adapter.out.http;

import com.andaru.ecommerce.payment.application.port.OrderWebhook;
import com.andaru.ecommerce.payment.domain.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class RestOrderWebhook implements OrderWebhook {

	private static final Logger log = LoggerFactory.getLogger(RestOrderWebhook.class);

	private final RestClient http;
	private final String secret;

	RestOrderWebhook(
			@Value("${order.base-url}") String baseUrl, @Value("${payment.webhook-secret}") String secret) {
		this.http = RestClient.builder().baseUrl(baseUrl).build();
		this.secret = secret;
	}

	@Override
	public void notify(Payment payment) {
		try {
			http.post()
					.uri("/api/1.0/orders/payments/webhook")
					.contentType(MediaType.APPLICATION_JSON)
					.header("X-Webhook-Secret", secret)
					.body(new Body(payment.id(), payment.orderId(), payment.status().name()))
					.retrieve()
					.toBodilessEntity();
		} catch (RuntimeException exception) {
			log.warn("webhook failed for payment {}", payment.id(), exception);
		}
	}

	private record Body(java.util.UUID paymentId, java.util.UUID orderId, String status) {}
}
