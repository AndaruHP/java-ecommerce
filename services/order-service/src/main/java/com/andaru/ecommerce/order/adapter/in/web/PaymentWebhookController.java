package com.andaru.ecommerce.order.adapter.in.web;

import com.andaru.ecommerce.order.application.OrderService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/orders/payments", version = "1.0")
public class PaymentWebhookController {

	private final OrderService orders;
	private final byte[] expectedSecret;

	public PaymentWebhookController(
			OrderService orders, @Value("${payment.webhook-secret}") String webhookSecret) {
		this.orders = orders;
		this.expectedSecret = webhookSecret.getBytes(StandardCharsets.UTF_8);
	}

	@PostMapping("/webhook")
	public ResponseEntity<Void> webhook(
			@RequestHeader("X-Webhook-Secret") String secret, @Valid @RequestBody PaymentWebhookRequest request) {
		if (!MessageDigest.isEqual(expectedSecret, secret.getBytes(StandardCharsets.UTF_8))) {
			throw new UnauthorizedWebhookException();
		}
		orders.applyPayment(request.orderId(), request.status());
		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	}
}
