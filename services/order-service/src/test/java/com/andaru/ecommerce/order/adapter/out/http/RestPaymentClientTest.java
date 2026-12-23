package com.andaru.ecommerce.order.adapter.out.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(RestPaymentClient.class)
@TestPropertySource(properties = {"payment.base-url=http://payment.example", "inventory.oauth2=false"})
class RestPaymentClientTest {

	@Autowired
	private RestPaymentClient payments;

	@Autowired
	private MockRestServiceServer server;

	@Test
	void chargePostsOrderAndOutcome() {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000001");
		var paymentId = UUID.fromString("00000000-0000-4000-8000-000000000002");
		server.expect(requestTo("http://payment.example/api/1.0/payments"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(content().json("""
						{"orderId":"%s","outcome":"SUCCESS","amount":"150000.00","currency":"IDR"}
						""".formatted(orderId)))
				.andRespond(withSuccess(
						"""
								{"id":"%s","orderId":"%s","outcome":"SUCCESS","status":"SUCCEEDED"}
								"""
								.formatted(paymentId, orderId),
						MediaType.APPLICATION_JSON));

		var charged = payments.charge(orderId, "SUCCESS", "150000.00", "IDR");
		assertEquals(paymentId, charged.id());
		assertEquals("SUCCEEDED", charged.status());
		server.verify();
	}
}
