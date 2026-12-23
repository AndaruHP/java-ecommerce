package com.andaru.ecommerce.order.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
	private final String buyerId;
	private final String sellerId;
	private final String buyerEmail;
	private final BigDecimal unitAmount;
	private final String currency;
	private final BigDecimal payableAmount;
	private final String mockShipping;

	public Order(UUID id, String sku, int quantity) {
		this(id, sku, quantity, Status.PENDING_PAYMENT, null, null);
	}

	public Order(UUID id, String sku, int quantity, Status status) {
		this(id, sku, quantity, status, null, null);
	}

	public Order(UUID id, String sku, int quantity, Status status, String voucherCode) {
		this(id, sku, quantity, status, voucherCode, null);
	}

	public Order(UUID id, String sku, int quantity, Status status, String voucherCode, String buyerId) {
		this(
				id,
				sku,
				quantity,
				status,
				voucherCode,
				buyerId,
				null,
				null,
				BigDecimal.ZERO.setScale(2),
				"IDR",
				BigDecimal.ZERO.setScale(2),
				"SUCCESS");
	}

	public Order(
			UUID id,
			String sku,
			int quantity,
			Status status,
			String voucherCode,
			String buyerId,
			String sellerId,
			String buyerEmail,
			BigDecimal unitAmount,
			String currency,
			BigDecimal payableAmount,
			String mockShipping) {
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
		this.buyerId = blankToNull(buyerId);
		this.sellerId = blankToNull(sellerId);
		this.buyerEmail = blankToNull(buyerEmail);
		this.unitAmount = money(unitAmount);
		this.currency = currency == null || currency.isBlank() ? "IDR" : currency.trim().toUpperCase(Locale.ROOT);
		this.payableAmount = money(payableAmount);
		this.mockShipping = mockShipping == null || mockShipping.isBlank() ? "SUCCESS" : mockShipping.trim().toUpperCase(Locale.ROOT);
	}

	public Order paid() {
		return copy(Status.PAID);
	}

	public Order failed() {
		return copy(Status.FAILED);
	}

	public Order withPayable(BigDecimal payable) {
		return new Order(
				id,
				sku,
				quantity,
				status,
				voucherCode,
				buyerId,
				sellerId,
				buyerEmail,
				unitAmount,
				currency,
				payable,
				mockShipping);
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

	public String buyerId() {
		return buyerId;
	}

	public String sellerId() {
		return sellerId;
	}

	public String buyerEmail() {
		return buyerEmail;
	}

	public BigDecimal unitAmount() {
		return unitAmount;
	}

	public String currency() {
		return currency;
	}

	public BigDecimal payableAmount() {
		return payableAmount;
	}

	public String mockShipping() {
		return mockShipping;
	}

	private Order copy(Status status) {
		return new Order(
				id,
				sku,
				quantity,
				status,
				voucherCode,
				buyerId,
				sellerId,
				buyerEmail,
				unitAmount,
				currency,
				payableAmount,
				mockShipping);
	}

	static String normalizeVoucher(String code) {
		if (code == null || code.isBlank()) {
			return null;
		}
		return code.trim().toUpperCase(Locale.ROOT);
	}

	private static String blankToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}

	private static BigDecimal money(BigDecimal amount) {
		if (amount == null) {
			return BigDecimal.ZERO.setScale(2, RoundingMode.UNNECESSARY);
		}
		return amount.setScale(2, RoundingMode.HALF_EVEN);
	}
}
