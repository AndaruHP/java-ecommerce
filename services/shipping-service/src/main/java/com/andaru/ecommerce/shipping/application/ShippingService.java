package com.andaru.ecommerce.shipping.application;

import com.andaru.ecommerce.shipping.application.port.ShipmentRepository;
import com.andaru.ecommerce.shipping.domain.Rate;
import com.andaru.ecommerce.shipping.domain.Shipment;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ShippingService {

	private final ShipmentRepository shipments;

	public ShippingService(ShipmentRepository shipments) {
		this.shipments = shipments;
	}

	public List<Rate> rates(int quantity) {
		if (quantity < 1) {
			throw new IllegalArgumentException("quantity must be >= 1");
		}
		return List.of(
				new Rate("JNE", "REG", 15_000 * quantity, "IDR", 3),
				new Rate("JNE", "YES", 22_000 * quantity, "IDR", 1),
				new Rate("JNT", "EZ", 12_000 * quantity, "IDR", 4));
	}

	public Shipment create(UUID orderId, String sku, int quantity, String courier, Shipment.Outcome outcome) {
		var existing = shipments.findByOrderId(orderId);
		if (existing.isPresent()) {
			var shipment = existing.get();
			if (shipment.status() == Shipment.Status.REJECTED) {
				throw new ShipmentRejectedException(orderId);
			}
			return shipment;
		}
		var rate = pick(courier, quantity);
		if (outcome == Shipment.Outcome.FAILURE) {
			shipments.save(new Shipment(
					UUID.randomUUID(),
					orderId,
					sku,
					quantity,
					rate.courier(),
					rate.amount(),
					rate.currency(),
					Shipment.Status.REJECTED));
			throw new ShipmentRejectedException(orderId);
		}
		return shipments.save(new Shipment(
				UUID.randomUUID(),
				orderId,
				sku,
				quantity,
				rate.courier(),
				rate.amount(),
				rate.currency(),
				Shipment.Status.CREATED));
	}

	public Shipment get(UUID id) {
		return shipments.findById(id).orElseThrow(() -> new ShipmentNotFoundException(id));
	}

	public Shipment getByOrderId(UUID orderId) {
		return shipments.findByOrderId(orderId).orElseThrow(() -> new ShipmentNotFoundException(orderId));
	}

	private Rate pick(String courier, int quantity) {
		var code = courier == null ? "" : courier.trim().toUpperCase(Locale.ROOT);
		return rates(quantity).stream()
				.filter(rate -> rate.courier().equals(code))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("unknown courier: " + courier));
	}
}
