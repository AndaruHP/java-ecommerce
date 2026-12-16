package com.andaru.ecommerce.order.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderTest {

	@Test
	void createsOrder() {
		var id = UUID.randomUUID();
		var order = new Order(id, " MUG-RED ", 2);
		assertEquals(id, order.id());
		assertEquals("MUG-RED", order.sku());
		assertEquals(2, order.quantity());
		assertEquals(Order.Status.PENDING_PAYMENT, order.status());
		org.junit.jupiter.api.Assertions.assertNull(order.voucherCode());
	}

	@Test
	void storesVoucherUppercase() {
		var order = new Order(UUID.randomUUID(), "MUG-RED", 1, Order.Status.PENDING_PAYMENT, "save10");
		assertEquals("SAVE10", order.voucherCode());
		assertEquals("SAVE10", order.paid().voucherCode());
	}

	@Test
	void storesBuyer() {
		var order = new Order(UUID.randomUUID(), "MUG-RED", 1, Order.Status.PENDING_PAYMENT, null, " buyer-1 ");
		assertEquals("buyer-1", order.buyerId());
		assertEquals("buyer-1", order.paid().buyerId());
	}

	@Test
	void rejectsBlankSku() {
		assertThrows(IllegalArgumentException.class, () -> new Order(UUID.randomUUID(), "  ", 1));
	}

	@Test
	void rejectsZeroQuantity() {
		assertThrows(IllegalArgumentException.class, () -> new Order(UUID.randomUUID(), "MUG-RED", 0));
	}
}
