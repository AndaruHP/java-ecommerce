package com.andaru.ecommerce.shipping.adapter.in.web;

import com.andaru.ecommerce.shipping.domain.Rate;
import com.andaru.ecommerce.shipping.domain.Shipment;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

record CreateShipmentRequest(
		@NotNull UUID orderId,
		@NotBlank String sku,
		@Min(1) int quantity,
		@NotBlank String courier,
		@NotNull Shipment.Outcome outcome) {}

record RateResponse(String courier, String service, int amount, String currency, int etaDays) {

	static RateResponse from(Rate rate) {
		return new RateResponse(rate.courier(), rate.service(), rate.amount(), rate.currency(), rate.etaDays());
	}
}

record ShipmentResponse(
		UUID id,
		UUID orderId,
		String sku,
		int quantity,
		String courier,
		int amount,
		String currency,
		Shipment.Status status) {

	static ShipmentResponse from(Shipment shipment) {
		return new ShipmentResponse(
				shipment.id(),
				shipment.orderId(),
				shipment.sku(),
				shipment.quantity(),
				shipment.courier(),
				shipment.amount(),
				shipment.currency(),
				shipment.status());
	}
}
