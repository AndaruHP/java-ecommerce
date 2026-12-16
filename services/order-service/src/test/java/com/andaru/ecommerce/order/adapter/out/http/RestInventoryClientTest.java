package com.andaru.ecommerce.order.adapter.out.http;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.andaru.ecommerce.order.application.InventoryRejectedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(RestInventoryClient.class)
@TestPropertySource(properties = {"inventory.base-url=http://inventory.example", "inventory.oauth2=false"})
class RestInventoryClientTest {

	@Autowired
	private RestInventoryClient inventory;

	@Autowired
	private MockRestServiceServer server;

	@Test
	void reservePostsQuantity() {
		server.expect(requestTo("http://inventory.example/api/1.0/stock/MUG-RED/reserve"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(content().json("{\"quantity\":2}"))
				.andRespond(withSuccess("{\"sku\":\"MUG-RED\",\"available\":8}", MediaType.APPLICATION_JSON));

		inventory.reserve("MUG-RED", 2);
		server.verify();
	}

	@Test
	void reserveConflictBecomesRejected() {
		server.expect(requestTo("http://inventory.example/api/1.0/stock/MUG-RED/reserve"))
				.andExpect(method(HttpMethod.POST))
				.andRespond(withStatus(HttpStatus.CONFLICT)
						.contentType(MediaType.APPLICATION_PROBLEM_JSON)
						.body("{\"title\":\"Insufficient Stock\",\"status\":409}"));

		assertThrows(InventoryRejectedException.class, () -> inventory.reserve("MUG-RED", 2));
		server.verify();
	}

	@Test
	void releasePostsQuantity() {
		server.expect(requestTo("http://inventory.example/api/1.0/stock/MUG-RED/release"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(content().json("{\"quantity\":2}"))
				.andRespond(withSuccess("{\"sku\":\"MUG-RED\",\"available\":10}", MediaType.APPLICATION_JSON));

		inventory.release("MUG-RED", 2);
		server.verify();
	}
}
