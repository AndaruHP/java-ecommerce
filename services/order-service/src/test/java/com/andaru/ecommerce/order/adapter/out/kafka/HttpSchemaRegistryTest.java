package com.andaru.ecommerce.order.adapter.out.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

class HttpSchemaRegistryTest {

	private static final MediaType REGISTRY_JSON =
			MediaType.parseMediaType("application/vnd.schemaregistry.v1+json");

	@Test
	void registerSendsSchemaJsonAndReadsId() {
		var builder = RestClient.builder().baseUrl("http://registry.example");
		var server = MockRestServiceServer.bindTo(builder).build();
		var registry = new HttpSchemaRegistry(builder.build(), JsonMapper.builder().build());
		var schema = "{\"type\":\"string\"}";

		server.expect(requestTo("http://registry.example/subjects/order.order.placed.v1-value/versions"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(content().json("{\"schema\":\"{\\\"type\\\":\\\"string\\\"}\"}"))
				.andRespond(withSuccess("{\"id\":7}", REGISTRY_JSON));

		assertEquals(7, registry.register(OrderPlacedAvro.SUBJECT, schema));
		server.verify();
	}

	@Test
	void schemaByIdReadsSchemaText() {
		var builder = RestClient.builder().baseUrl("http://registry.example");
		var server = MockRestServiceServer.bindTo(builder).build();
		var registry = new HttpSchemaRegistry(builder.build(), JsonMapper.builder().build());

		server.expect(requestTo("http://registry.example/schemas/ids/7"))
				.andExpect(method(HttpMethod.GET))
				.andRespond(withSuccess("{\"schema\":\"{\\\"type\\\":\\\"string\\\"}\"}", REGISTRY_JSON));

		assertEquals("{\"type\":\"string\"}", registry.schemaById(7));
		server.verify();
	}
}
