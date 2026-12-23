package com.andaru.ecommerce.order.adapter.out.http;

import com.andaru.ecommerce.order.application.ShipmentRejectedException;
import com.andaru.ecommerce.order.application.port.ShippingClient;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
class RestShippingClient implements ShippingClient {

	private final RestClient restClient;

	RestShippingClient(RestClient.Builder builder, @Value("${shipping.base-url}") String baseUrl) {
		this.restClient = builder.baseUrl(baseUrl).build();
	}

	@Override
	public Result create(UUID orderId, String sku, int quantity, String courier, String outcome) {
		try {
			var body = restClient
					.post()
					.uri("/api/1.0/shipping/shipments")
					.contentType(MediaType.APPLICATION_JSON)
					.body(new CreateBody(orderId, sku, quantity, courier, outcome))
					.retrieve()
					.body(CreateResponse.class);
			if (body == null) {
				throw new IllegalStateException("shipping-service returned an empty body");
			}
			return new Result(body.id(), body.orderId(), body.courier(), body.status());
		} catch (RestClientResponseException exception) {
			if (exception.getStatusCode() == HttpStatus.CONFLICT) {
				throw new ShipmentRejectedException(orderId);
			}
			throw exception;
		}
	}

	@Override
	public java.util.Optional<Result> findByOrderId(UUID orderId) {
		try {
			var body = restClient
					.get()
					.uri("/api/1.0/shipping/shipments/by-order/{orderId}", orderId)
					.retrieve()
					.body(CreateResponse.class);
			if (body == null) {
				return java.util.Optional.empty();
			}
			return java.util.Optional.of(new Result(body.id(), body.orderId(), body.courier(), body.status()));
		} catch (RestClientResponseException exception) {
			if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
				return java.util.Optional.empty();
			}
			throw exception;
		}
	}

	private record CreateBody(UUID orderId, String sku, int quantity, String courier, String outcome) {}

	private record CreateResponse(UUID id, UUID orderId, String sku, int quantity, String courier, String status) {}
}
