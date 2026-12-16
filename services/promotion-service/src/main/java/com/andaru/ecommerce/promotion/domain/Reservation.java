package com.andaru.ecommerce.promotion.domain;

import java.util.Objects;
import java.util.UUID;

public final class Reservation {

	private final UUID orderId;
	private final String code;
	private final int percentOff;

	public Reservation(UUID orderId, String code, int percentOff) {
		this.orderId = Objects.requireNonNull(orderId, "orderId");
		if (code == null || code.isBlank()) {
			throw new IllegalArgumentException("code must not be blank");
		}
		this.code = code.trim().toUpperCase();
		this.percentOff = percentOff;
	}

	public UUID orderId() {
		return orderId;
	}

	public String code() {
		return code;
	}

	public int percentOff() {
		return percentOff;
	}
}
