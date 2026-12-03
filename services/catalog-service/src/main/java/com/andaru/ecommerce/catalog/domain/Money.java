package com.andaru.ecommerce.catalog.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

public record Money(BigDecimal amount, Currency currency) {

	public Money {
		Objects.requireNonNull(amount, "amount");
		Objects.requireNonNull(currency, "currency");
		int scale = fractionDigits(currency);
		if (amount.scale() > scale) {
			throw new IllegalArgumentException(
					"amount scale " + amount.scale() + " exceeds " + currency.getCurrencyCode()
							+ " minor units (" + scale + ")");
		}
		amount = amount.setScale(scale, RoundingMode.UNNECESSARY);
	}

	public static Money of(String amount, String currencyCode) {
		return new Money(new BigDecimal(amount), Currency.getInstance(currencyCode));
	}

	public static Money ofMinor(long minorUnits, Currency currency) {
		int scale = fractionDigits(currency);
		return new Money(BigDecimal.valueOf(minorUnits, scale), currency);
	}

	public long toMinorUnits() {
		return amount.movePointRight(amount.scale()).longValueExact();
	}

	public Money plus(Money other) {
		requireSameCurrency(other);
		return new Money(amount.add(other.amount), currency);
	}

	public int compareTo(Money other) {
		requireSameCurrency(other);
		return amount.compareTo(other.amount);
	}

	public boolean isPositive() {
		return amount.signum() > 0;
	}

	private void requireSameCurrency(Money other) {
		Objects.requireNonNull(other, "other");
		if (!currency.equals(other.currency)) {
			throw new IllegalArgumentException(
					"currency mismatch: " + currency.getCurrencyCode() + " vs " + other.currency.getCurrencyCode());
		}
	}

	private static int fractionDigits(Currency currency) {
		int digits = currency.getDefaultFractionDigits();
		return Math.max(digits, 0);
	}
}
