package com.andaru.ecommerce.payment.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Currency;
import org.junit.jupiter.api.Test;

class MoneyTest {

	@Test
	void tenPercentOfFakeGrossIsTenThousand() {
		var commission = Money.of("100000.00", "IDR").percent(10);
		assertEquals(Money.of("10000.00", "IDR"), commission);
		assertEquals(Money.of("90000.00", "IDR"), Money.of("100000.00", "IDR").minus(commission));
	}

	@Test
	void percentUsesHalfEven() {
		assertEquals(Money.of("10.00", "IDR"), Money.of("100.01", "IDR").percent(10));
	}

	@Test
	void allocatePutsRemainderOnFirstShares() {
		var parts = Money.of("100.01", "IDR").allocate(10);
		assertEquals(10, parts.size());
		assertEquals(Money.of("10.01", "IDR"), parts.getFirst());
		assertEquals(Money.of("10.00", "IDR"), parts.get(1));
		assertEquals(
				Money.of("100.01", "IDR"),
				parts.stream().reduce(Money.of("0.00", "IDR"), Money::plus));
	}

	@Test
	void allocateRejectsZeroParts() {
		assertThrows(IllegalArgumentException.class, () -> Money.of("1.00", "IDR").allocate(0));
	}

	@Test
	void ofMinorRoundTrips() {
		assertEquals(Money.of("10000.00", "IDR"), Money.ofMinor(1_000_000L, Currency.getInstance("IDR")));
	}
}
