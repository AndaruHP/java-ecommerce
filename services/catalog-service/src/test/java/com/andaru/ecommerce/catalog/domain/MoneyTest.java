package com.andaru.ecommerce.catalog.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class MoneyTest {

	@Test
	void idrUsesTwoFractionDigits() {
		Money money = Money.of("25000", "IDR");
		assertEquals(new BigDecimal("25000.00"), money.amount());
		assertEquals(2, money.amount().scale());
		assertEquals(2_500_000L, money.toMinorUnits());
	}

	@Test
	void rejectsScaleBeyondCurrencyMinorUnits() {
		assertThrows(IllegalArgumentException.class, () -> Money.of("25000.001", "IDR"));
	}

	@Test
	void jpyUsesZeroFractionDigits() {
		Money money = Money.of("100", "JPY");
		assertEquals(0, money.amount().scale());
		assertEquals(100L, money.toMinorUnits());
	}

	@Test
	void plusSameCurrency() {
		Money total = Money.of("10000.00", "IDR").plus(Money.of("5000.50", "IDR"));
		assertEquals(Money.of("15000.50", "IDR"), total);
	}

	@Test
	void plusRejectsCurrencyMismatch() {
		Money idr = Money.of("10000.00", "IDR");
		Money usd = Money.of("1.00", "USD");
		assertThrows(IllegalArgumentException.class, () -> idr.plus(usd));
		assertThrows(IllegalArgumentException.class, () -> idr.compareTo(usd));
	}

	@Test
	void ofMinorRoundTrips() {
		Currency idr = Currency.getInstance("IDR");
		Money money = Money.ofMinor(2_500_000L, idr);
		assertEquals(Money.of("25000.00", "IDR"), money);
		assertEquals(2_500_000L, money.toMinorUnits());
	}

	@Test
	void zeroIsNotPositive() {
		assertTrue(Money.of("1.00", "IDR").isPositive());
		assertFalse(Money.of("0.00", "IDR").isPositive());
	}
}
