package com.andaru.ecommerce.inventory.adapter.in.kafka;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

final class HttpSchemaRegistry implements SchemaRegistry {

	private static final MediaType REGISTRY_JSON =
			MediaType.parseMediaType("application/vnd.schemaregistry.v1+json");

	private final RestClient http;

	HttpSchemaRegistry(String baseUrl) {
		this.http = RestClient.builder().baseUrl(baseUrl).build();
	}

	@Override
	public int register(String subject, String schema) {
		try {
			var body = http.post()
					.uri("/subjects/{subject}/versions", subject)
					.contentType(REGISTRY_JSON)
					.body(new RegisterRequest(schema))
					.retrieve()
					.body(RegisterResponse.class);
			if (body == null) {
				throw new IllegalStateException("schema registry returned an empty body");
			}
			return body.id();
		} catch (RestClientResponseException exception) {
			if (exception.getStatusCode() == HttpStatus.CONFLICT) {
				throw new IncompatibleSchemaException(
						"BACKWARD rejected for " + subject + ": " + exception.getResponseBodyAsString());
			}
			throw exception;
		}
	}

	@Override
	public String schemaById(int id) {
		var body = http.get()
				.uri("/schemas/ids/{id}", id)
				.retrieve()
				.body(SchemaResponse.class);
		if (body == null || body.schema() == null) {
			throw new IllegalArgumentException("unknown schema id " + id);
		}
		return body.schema();
	}

	private record RegisterRequest(String schema) {}

	private record RegisterResponse(int id) {}

	private record SchemaResponse(String schema) {}
}
