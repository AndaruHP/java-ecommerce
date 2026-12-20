package com.andaru.ecommerce.shipping.adapter.out.persistence;

import com.andaru.ecommerce.shipping.domain.Shipment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "shipments")
class ShipmentEntity {

	@Id
	private UUID id;

	@Column(name = "order_id", nullable = false, unique = true)
	private UUID orderId;

	@Column(nullable = false, length = 64)
	private String sku;

	@Column(nullable = false)
	private int quantity;

	@Column(nullable = false, length = 32)
	private String courier;

	@Column(nullable = false)
	private int amount;

	@Column(nullable = false, length = 3)
	private String currency;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private Shipment.Status status;

	protected ShipmentEntity() {}

	static ShipmentEntity from(Shipment shipment) {
		var entity = new ShipmentEntity();
		entity.id = shipment.id();
		entity.orderId = shipment.orderId();
		entity.sku = shipment.sku();
		entity.quantity = shipment.quantity();
		entity.courier = shipment.courier();
		entity.amount = shipment.amount();
		entity.currency = shipment.currency();
		entity.status = shipment.status();
		return entity;
	}

	Shipment toDomain() {
		return new Shipment(id, orderId, sku, quantity, courier, amount, currency, status);
	}
}
