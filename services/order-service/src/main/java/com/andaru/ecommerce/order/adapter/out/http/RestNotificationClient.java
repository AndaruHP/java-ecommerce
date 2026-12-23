package com.andaru.ecommerce.order.adapter.out.http;

import com.andaru.ecommerce.order.application.port.NotificationClient;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
class RestNotificationClient implements NotificationClient {

	private final RestClient restClient;

	RestNotificationClient(RestClient.Builder builder, @Value("${notification.base-url}") String baseUrl) {
		this.restClient = builder.baseUrl(baseUrl).build();
	}

	@Override
	public Optional<Result> findByOrderId(UUID orderId) {
		try {
			var body = restClient
					.get()
					.uri("/api/1.0/notifications/deliveries/{orderId}", orderId)
					.retrieve()
					.body(DeliveryBody.class);
			if (body == null) {
				return Optional.empty();
			}
			return Optional.of(new Result(body.orderId(), body.to(), body.sku(), body.quantity(), body.sentAt()));
		} catch (RestClientResponseException exception) {
			if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
				return Optional.empty();
			}
			throw exception;
		}
	}

	private record DeliveryBody(UUID orderId, String to, String sku, int quantity, Instant sentAt) {}
}
