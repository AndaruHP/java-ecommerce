package com.andaru.ecommerce.order.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.order.application.InventoryRejectedException;
import com.andaru.ecommerce.order.application.OrderNotOwnedException;
import com.andaru.ecommerce.order.application.OrderService;
import com.andaru.ecommerce.order.application.SagaNotFoundException;
import com.andaru.ecommerce.order.application.VoucherRejectedException;
import com.andaru.ecommerce.order.domain.Order;
import com.andaru.ecommerce.order.domain.Saga;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = OrderController.class)
@Import({SecurityConfig.class, OrderExceptionHandler.class})
class OrderControllerTest {

	private static final MediaType PROBLEM_JSON = MediaType.parseMediaType("application/problem+json");
	private static final String ORDERS = "/api/1.0/orders";
	private static final String KEY = "idem-1";

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private OrderService orders;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void placeReturnsCreated() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(orders.place(KEY, "SUCCESS", "SUCCESS", null, "user", null)).thenReturn(new Order(id, "MUG-RED", 2, Order.Status.PAID, null, "user"));
		mvc.perform(post(ORDERS)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.header("Idempotency-Key", KEY))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(id.toString()))
				.andExpect(jsonPath("$.sku").value("MUG-RED"))
				.andExpect(jsonPath("$.quantity").value(2))
				.andExpect(jsonPath("$.status").value("PAID"));
	}

	@Test
	void placeWhenInventoryRejectsReturnsConflict() throws Exception {
		when(orders.place(KEY, "SUCCESS", "SUCCESS", null, "user", null)).thenThrow(new InventoryRejectedException("MUG-RED", 409));
		mvc.perform(post(ORDERS)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.header("Idempotency-Key", KEY))
				.andExpect(status().isConflict())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Inventory Rejected"));
	}

	@Test
	void placeWhenCircuitOpenReturnsServiceUnavailable() throws Exception {
		var breaker = CircuitBreaker.ofDefaults("inventory");
		breaker.transitionToOpenState();
		when(orders.place(KEY, "SUCCESS", "SUCCESS", null, "user", null)).thenThrow(CallNotPermittedException.createCallNotPermittedException(breaker));
		mvc.perform(post(ORDERS)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.header("Idempotency-Key", KEY))
				.andExpect(status().isServiceUnavailable())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Inventory Circuit Open"));
	}

	@Test
	void placeForwardsVoucherHeader() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(orders.place(KEY, "SUCCESS", "SUCCESS", "SAVE10", "user", null))
				.thenReturn(new Order(id, "MUG-RED", 2, Order.Status.PAID, "SAVE10", "user"));
		mvc.perform(post(ORDERS)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.header("Idempotency-Key", KEY)
						.header("X-Voucher", "SAVE10"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.voucherCode").value("SAVE10"));
	}

	@Test
	void placeWhenVoucherRejectsReturnsConflict() throws Exception {
		when(orders.place(KEY, "SUCCESS", "SUCCESS", "NOPE", "user", null)).thenThrow(new VoucherRejectedException("NOPE"));
		mvc.perform(post(ORDERS)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.header("Idempotency-Key", KEY)
						.header("X-Voucher", "NOPE"))
				.andExpect(status().isConflict())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Voucher Rejected"));
	}

	@Test
	void placeWithoutTokenIsUnauthorized() throws Exception {
		mvc.perform(post(ORDERS)).andExpect(status().isUnauthorized());
	}

	@Test
	void placeAsSellerIsForbidden() throws Exception {
		mvc.perform(post(ORDERS)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_seller")))
						.header("Idempotency-Key", KEY))
				.andExpect(status().isForbidden());
	}

	@Test
	void placeWithoutIdempotencyKeyIsBadRequest() throws Exception {
		mvc.perform(post(ORDERS).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer"))))
				.andExpect(status().isBadRequest());
	}

	@Test
	void sagaReturnsTracking() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		var started = Instant.parse("2026-01-01T00:00:00Z");
		when(orders.saga(id, "user")).thenReturn(Saga.start(id, started, Duration.ofSeconds(10)));
		mvc.perform(get(ORDERS + "/" + id + "/saga").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.orderId").value(id.toString()))
				.andExpect(jsonPath("$.status").value("RUNNING"))
				.andExpect(jsonPath("$.lastStep").value("RESERVED"));
	}

	@Test
	void listReturnsTheCallersOrders() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(orders.listForBuyer("user"))
				.thenReturn(List.of(new Order(id, "MUG-RED", 1, Order.Status.PAID, null, "user")));
		mvc.perform(get(ORDERS).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(id.toString()))
				.andExpect(jsonPath("$[0].buyerId").value("user"));
	}

	@Test
	void getSomeoneElsesOrderIsForbidden() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(orders.getForBuyer(id, "user")).thenThrow(new OrderNotOwnedException(id));
		mvc.perform(get(ORDERS + "/" + id).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer"))))
				.andExpect(status().isForbidden())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Order Not Owned"));
	}

	@Test
	void sagaMissingReturnsNotFound() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(orders.saga(id, "user")).thenThrow(new SagaNotFoundException(id));
		mvc.perform(get(ORDERS + "/" + id + "/saga").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer"))))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Saga Not Found"));
	}
}
