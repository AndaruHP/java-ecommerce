package com.andaru.ecommerce.order.adapter.out.persistence;

import com.andaru.ecommerce.order.domain.Order;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "orders")
class OrderEntity {

	@Id
	private UUID id;

	@Column(nullable = false, length = 64)
	private String sku;

	@Column(nullable = false)
	private int quantity;

	@Column(nullable = false, length = 32)
	private String status;

	@Column(name = "voucher_code", length = 64)
	private String voucherCode;

	@Column(name = "buyer_id", length = 64)
	private String buyerId;

	@Column(name = "seller_id", length = 64)
	private String sellerId;

	@Column(name = "buyer_email", length = 200)
	private String buyerEmail;

	@Column(name = "unit_amount", precision = 19, scale = 2)
	private BigDecimal unitAmount;

	@Column(length = 3)
	private String currency;

	@Column(name = "payable_amount", precision = 19, scale = 2)
	private BigDecimal payableAmount;

	@Column(name = "mock_shipping", length = 16)
	private String mockShipping;

	protected OrderEntity() {}

	static OrderEntity from(Order order) {
		var entity = new OrderEntity();
		entity.id = order.id();
		entity.sku = order.sku();
		entity.quantity = order.quantity();
		entity.status = order.status().name();
		entity.voucherCode = order.voucherCode();
		entity.buyerId = order.buyerId();
		entity.sellerId = order.sellerId();
		entity.buyerEmail = order.buyerEmail();
		entity.unitAmount = order.unitAmount();
		entity.currency = order.currency();
		entity.payableAmount = order.payableAmount();
		entity.mockShipping = order.mockShipping();
		return entity;
	}

	Order toDomain() {
		return new Order(
				id,
				sku,
				quantity,
				Order.Status.valueOf(status),
				voucherCode,
				buyerId,
				sellerId,
				buyerEmail,
				unitAmount,
				currency,
				payableAmount,
				mockShipping);
	}
}
