package com.andaru.ecommerce.shipping.domain;

import java.util.Objects;

public final class Rate {

	private final String courier;
	private final String service;
	private final int amount;
	private final String currency;
	private final int etaDays;

	public Rate(String courier, String service, int amount, String currency, int etaDays) {
		if (courier == null || courier.isBlank()) {
			throw new IllegalArgumentException("courier must not be blank");
		}
		if (service == null || service.isBlank()) {
			throw new IllegalArgumentException("service must not be blank");
		}
		if (amount < 0) {
			throw new IllegalArgumentException("amount must be >= 0");
		}
		if (currency == null || currency.isBlank()) {
			throw new IllegalArgumentException("currency must not be blank");
		}
		if (etaDays < 1) {
			throw new IllegalArgumentException("etaDays must be >= 1");
		}
		this.courier = courier.trim();
		this.service = service.trim();
		this.amount = amount;
		this.currency = currency.trim();
		this.etaDays = etaDays;
	}

	public String courier() {
		return courier;
	}

	public String service() {
		return service;
	}

	public int amount() {
		return amount;
	}

	public String currency() {
		return currency;
	}

	public int etaDays() {
		return etaDays;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Rate rate)) {
			return false;
		}
		return amount == rate.amount
				&& etaDays == rate.etaDays
				&& courier.equals(rate.courier)
				&& service.equals(rate.service)
				&& currency.equals(rate.currency);
	}

	@Override
	public int hashCode() {
		return Objects.hash(courier, service, amount, currency, etaDays);
	}
}
