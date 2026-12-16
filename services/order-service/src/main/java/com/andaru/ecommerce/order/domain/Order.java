package com.andaru.ecommerce.order.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class Order {

	public enum Status {
		PENDING_PAYMENT,
		PAID,
		FAILED
	}

	private final UUID id;
	private final String sku;
	private final int quantity;
	private final Status status;
	private final String voucherCode;

	public Order(UUID id, String sku, int quantity) {
		this(id, sku, quantity, Status.PENDING_PAYMENT, null);
	}

	public Order(UUID id, String sku, int quantity, Status status) {
		this(id, sku, quantity, status, null);
	}

	public Order(UUID id, String sku, int quantity, Status status, String voucherCode) {
		this.id = Objects.requireNonNull(id, "id");
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("SKU code must not be blank");
		}
		if (quantity < 1) {
			throw new IllegalArgumentException("quantity must be >= 1");
		}
		this.sku = sku.trim();
		this.quantity = quantity;
		this.status = Objects.requireNonNull(status, "status");
		this.voucherCode = normalizeVoucher(voucherCode);
	}

	public Order paid() {
		return new Order(id, sku, quantity, Status.PAID, voucherCode);
	}

	public Order failed() {
		return new Order(id, sku, quantity, Status.FAILED, voucherCode);
	}

	public boolean hasVoucher() {
		return voucherCode != null;
	}

	public UUID id() {
		return id;
	}

	public String sku() {
		return sku;
	}

	public int quantity() {
		return quantity;
	}

	public Status status() {
		return status;
	}

	public String voucherCode() {
		return voucherCode;
	}

	static String normalizeVoucher(String code) {
		if (code == null || code.isBlank()) {
			return null;
		}
		return code.trim().toUpperCase(Locale.ROOT);
	}
}
