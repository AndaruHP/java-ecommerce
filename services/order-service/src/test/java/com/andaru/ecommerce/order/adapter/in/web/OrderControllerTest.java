package com.andaru.ecommerce.order.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.order.application.InventoryRejectedException;
import com.andaru.ecommerce.order.application.OrderService;
import com.andaru.ecommerce.order.domain.Order;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = OrderController.class)
class OrderControllerTest {

	private static final MediaType PROBLEM_JSON = MediaType.parseMediaType("application/problem+json");
	private static final String ORDERS = "/api/1.0/orders";

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private OrderService orders;

	@Test
	void placeReturnsCreated() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(orders.place("MUG-RED", 2)).thenReturn(new Order(id, "MUG-RED", 2));
		mvc.perform(post(ORDERS)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"sku":"MUG-RED","quantity":2}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(id.toString()))
				.andExpect(jsonPath("$.sku").value("MUG-RED"))
				.andExpect(jsonPath("$.quantity").value(2));
	}

	@Test
	void placeWhenInventoryRejectsReturnsConflict() throws Exception {
		when(orders.place("MUG-RED", 99)).thenThrow(new InventoryRejectedException("MUG-RED", 409));
		mvc.perform(post(ORDERS)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"sku":"MUG-RED","quantity":99}
								"""))
				.andExpect(status().isConflict())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Inventory Rejected"));
	}

	@Test
	void placeWhenCircuitOpenReturnsServiceUnavailable() throws Exception {
		var breaker = CircuitBreaker.ofDefaults("inventory");
		breaker.transitionToOpenState();
		when(orders.place("MUG-RED", 1))
				.thenThrow(CallNotPermittedException.createCallNotPermittedException(breaker));
		mvc.perform(post(ORDERS)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"sku":"MUG-RED","quantity":1}
								"""))
				.andExpect(status().isServiceUnavailable())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Inventory Circuit Open"));
	}
}
