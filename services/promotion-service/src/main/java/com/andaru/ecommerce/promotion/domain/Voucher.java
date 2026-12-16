package com.andaru.ecommerce.promotion.domain;

import java.util.Objects;

public final class Voucher {

	private final String code;
	private final int percentOff;
	private final int remaining;

	public Voucher(String code, int percentOff, int remaining) {
		if (code == null || code.isBlank()) {
			throw new IllegalArgumentException("code must not be blank");
		}
		if (percentOff < 1 || percentOff > 100) {
			throw new IllegalArgumentException("percentOff must be 1..100");
		}
		if (remaining < 0) {
			throw new IllegalArgumentException("remaining must be >= 0");
		}
		this.code = code.trim().toUpperCase();
		this.percentOff = percentOff;
		this.remaining = remaining;
	}

	public Voucher reserve() {
		if (remaining < 1) {
			throw new IllegalStateException("voucher " + code + " is exhausted");
		}
		return new Voucher(code, percentOff, remaining - 1);
	}

	public Voucher release() {
		return new Voucher(code, percentOff, remaining + 1);
	}

	public String code() {
		return code;
	}

	public int percentOff() {
		return percentOff;
	}

	public int remaining() {
		return remaining;
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof Voucher voucher && code.equals(voucher.code);
	}

	@Override
	public int hashCode() {
		return Objects.hash(code);
	}
}
