package com.andaru.ecommerce.order.adapter.out.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.andaru.ecommerce.order.application.ShipmentRejectedException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(RestShippingClient.class)
@TestPropertySource(properties = {"shipping.base-url=http://shipping.example", "inventory.oauth2=false"})
class RestShippingClientTest {

	@Autowired
	private RestShippingClient shipping;

	@Autowired
	private MockRestServiceServer server;

	@Test
	void createPostsOrderAndCourier() {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000001");
		var shipmentId = UUID.fromString("00000000-0000-4000-8000-000000000002");
		server.expect(requestTo("http://shipping.example/api/1.0/shipping/shipments"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(content().json("""
						{"orderId":"%s","sku":"MUG-RED","quantity":2,"courier":"JNE","outcome":"SUCCESS"}
						""".formatted(orderId)))
				.andRespond(withSuccess(
						"""
								{"id":"%s","orderId":"%s","sku":"MUG-RED","quantity":2,"courier":"JNE","status":"CREATED"}
								"""
								.formatted(shipmentId, orderId),
						MediaType.APPLICATION_JSON));

		var created = shipping.create(orderId, "MUG-RED", 2, "JNE", "SUCCESS");
		assertEquals(shipmentId, created.id());
		assertEquals("CREATED", created.status());
		server.verify();
	}

	@Test
	void conflictBecomesRejected() {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000001");
		server.expect(requestTo("http://shipping.example/api/1.0/shipping/shipments"))
				.andExpect(method(HttpMethod.POST))
				.andRespond(withStatus(HttpStatus.CONFLICT));
		assertThrows(
				ShipmentRejectedException.class, () -> shipping.create(orderId, "MUG-RED", 1, "JNE", "FAILURE"));
		server.verify();
	}
}
