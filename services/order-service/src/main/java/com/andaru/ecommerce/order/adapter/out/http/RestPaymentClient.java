package com.andaru.ecommerce.order.adapter.out.http;

import com.andaru.ecommerce.order.application.port.PaymentClient;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class RestPaymentClient implements PaymentClient {

	private final RestClient restClient;

	RestPaymentClient(RestClient.Builder builder, @Value("${payment.base-url}") String baseUrl) {
		this.restClient = builder.baseUrl(baseUrl).build();
	}

	@Override
	public Result charge(UUID orderId, String outcome, String amount, String currency) {
		var body = restClient
				.post()
				.uri("/api/1.0/payments")
				.contentType(MediaType.APPLICATION_JSON)
				.body(new ChargeBody(orderId, outcome, amount, currency))
				.retrieve()
				.body(ChargeResponse.class);
		if (body == null) {
			throw new IllegalStateException("payment-service returned an empty body");
		}
		return new Result(body.id(), body.orderId(), body.status());
	}

	private record ChargeBody(UUID orderId, String outcome, String amount, String currency) {}

	private record ChargeResponse(UUID id, UUID orderId, String outcome, String status) {}
}
