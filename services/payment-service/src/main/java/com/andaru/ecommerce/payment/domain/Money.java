package com.andaru.ecommerce.payment.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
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

	public Money plus(Money other) {
		requireSameCurrency(other);
		return new Money(amount.add(other.amount), currency);
	}

	public Money minus(Money other) {
		requireSameCurrency(other);
		return new Money(amount.subtract(other.amount), currency);
	}

	public Money percent(int percent) {
		if (percent < 0 || percent > 100) {
			throw new IllegalArgumentException("percent must be 0..100");
		}
		int scale = fractionDigits(currency);
		var share = amount.multiply(BigDecimal.valueOf(percent))
				.divide(BigDecimal.valueOf(100), scale, RoundingMode.HALF_EVEN);
		return new Money(share, currency);
	}

	public List<Money> allocate(int parts) {
		if (parts < 1) {
			throw new IllegalArgumentException("parts must be >= 1");
		}
		long minor = amount.movePointRight(amount.scale()).longValueExact();
		long share = Math.floorDiv(minor, parts);
		long remainder = Math.floorMod(minor, parts);
		var result = new ArrayList<Money>(parts);
		for (int i = 0; i < parts; i++) {
			long units = share + (i < remainder ? 1 : 0);
			result.add(ofMinor(units, currency));
		}
		return List.copyOf(result);
	}

	public static Money ofMinor(long minorUnits, Currency currency) {
		int scale = fractionDigits(currency);
		return new Money(BigDecimal.valueOf(minorUnits, scale), currency);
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
