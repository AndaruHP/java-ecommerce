package com.andaru.ecommerce.order.adapter.out.http;

import com.andaru.ecommerce.order.application.VoucherRejectedException;
import com.andaru.ecommerce.order.application.port.PromotionClient;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
class RestPromotionClient implements PromotionClient {

	private final RestClient restClient;

	RestPromotionClient(RestClient.Builder builder, @Value("${promotion.base-url}") String baseUrl) {
		this.restClient = builder.baseUrl(baseUrl).build();
	}

	@Override
	public Result reserve(UUID orderId, String code) {
		try {
			var body = restClient
					.post()
					.uri("/api/1.0/promotions/reservations")
					.contentType(MediaType.APPLICATION_JSON)
					.body(new ReserveBody(orderId, code))
					.retrieve()
					.body(ReserveResponse.class);
			if (body == null) {
				throw new IllegalStateException("promotion-service returned an empty body");
			}
			return new Result(body.orderId(), body.code(), body.percentOff());
		} catch (RestClientResponseException exception) {
			if (exception.getStatusCode() == HttpStatus.CONFLICT) {
				throw new VoucherRejectedException(code);
			}
			throw exception;
		}
	}

	@Override
	public void release(UUID orderId) {
		restClient
				.post()
				.uri("/api/1.0/promotions/reservations/{orderId}/release", orderId)
				.retrieve()
				.toBodilessEntity();
	}

	private record ReserveBody(UUID orderId, String code) {}

	private record ReserveResponse(UUID orderId, String code, int percentOff) {}
}
