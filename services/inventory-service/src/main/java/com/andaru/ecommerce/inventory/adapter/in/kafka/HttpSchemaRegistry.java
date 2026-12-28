package com.andaru.ecommerce.inventory.adapter.in.kafka;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.json.JsonMapper;

final class HttpSchemaRegistry implements SchemaRegistry {

	private static final MediaType REGISTRY_JSON =
			MediaType.parseMediaType("application/vnd.schemaregistry.v1+json");

	private final RestClient http;
	private final JsonMapper json;

	HttpSchemaRegistry(String baseUrl) {
		this(RestClient.builder().baseUrl(baseUrl).build(), JsonMapper.builder().build());
	}

	HttpSchemaRegistry(RestClient http, JsonMapper json) {
		this.http = http;
		this.json = json;
	}

	@Override
	public int register(String subject, String schema) {
		try {
			// Schema Registry expects {"schema":"..."}. Send that JSON explicitly.
			var raw = http.post()
					.uri("/subjects/{subject}/versions", subject)
					.contentType(REGISTRY_JSON)
					.body(json.writeValueAsString(Map.of("schema", schema)))
					.retrieve()
					.body(String.class);
			if (raw == null || raw.isBlank()) {
				throw new IllegalStateException("schema registry returned an empty body");
			}
			var id = json.readTree(raw).path("id");
			if (!id.isNumber()) {
				throw new IllegalStateException("schema registry returned no id");
			}
			return id.asInt();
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
		var raw = http.get().uri("/schemas/ids/{id}", id).retrieve().body(String.class);
		if (raw == null || raw.isBlank()) {
			throw new IllegalArgumentException("unknown schema id " + id);
		}
		var schema = json.readTree(raw).path("schema");
		if (!schema.isString() || schema.asString().isBlank()) {
			throw new IllegalArgumentException("unknown schema id " + id);
		}
		return schema.asString();
	}
}
