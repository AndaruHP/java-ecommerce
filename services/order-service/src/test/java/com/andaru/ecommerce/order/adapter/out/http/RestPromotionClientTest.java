package com.andaru.ecommerce.order.adapter.out.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.andaru.ecommerce.order.application.VoucherRejectedException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(RestPromotionClient.class)
@TestPropertySource(properties = {"promotion.base-url=http://promotion.example", "inventory.oauth2=false"})
class RestPromotionClientTest {

	@Autowired
	private RestPromotionClient promotions;

	@Autowired
	private MockRestServiceServer server;

	@Test
	void reservePostsOrderAndCode() {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000001");
		server.expect(requestTo("http://promotion.example/api/1.0/promotions/reservations"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(content().json("""
						{"orderId":"%s","code":"SAVE10"}
						""".formatted(orderId)))
				.andRespond(withSuccess(
						"""
								{"orderId":"%s","code":"SAVE10","percentOff":10}
								""".formatted(orderId),
						MediaType.APPLICATION_JSON));

		var reserved = promotions.reserve(orderId, "SAVE10");
		assertEquals("SAVE10", reserved.code());
		assertEquals(10, reserved.percentOff());
		server.verify();
	}

	@Test
	void conflictBecomesRejected() {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000001");
		server.expect(requestTo("http://promotion.example/api/1.0/promotions/reservations"))
				.andExpect(method(HttpMethod.POST))
				.andRespond(withStatus(HttpStatus.CONFLICT));
		assertThrows(VoucherRejectedException.class, () -> promotions.reserve(orderId, "NOPE"));
		server.verify();
	}

	@Test
	void releasePostsOrderId() {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000001");
		server.expect(requestTo("http://promotion.example/api/1.0/promotions/reservations/" + orderId + "/release"))
				.andExpect(method(HttpMethod.POST))
				.andRespond(withStatus(HttpStatus.NO_CONTENT));
		promotions.release(orderId);
		server.verify();
	}
}
