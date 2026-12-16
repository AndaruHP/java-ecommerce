package com.andaru.ecommerce.notification.application;

import com.andaru.ecommerce.notification.application.port.DeliveryLog;
import com.andaru.ecommerce.notification.application.port.MailGateway;
import com.andaru.ecommerce.notification.domain.Delivery;
import java.time.Clock;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

	private final DeliveryLog deliveries;
	private final MailGateway mail;
	private final Clock clock;
	private final String buyerEmail;

	public NotificationService(
			DeliveryLog deliveries,
			MailGateway mail,
			Clock clock,
			@Value("${notification.buyer-email}") String buyerEmail) {
		this.deliveries = deliveries;
		this.mail = mail;
		this.clock = clock;
		this.buyerEmail = buyerEmail;
	}

	public Delivery confirm(UUID orderId, String sku, int quantity) {
		var existing = deliveries.findByOrderId(orderId);
		if (existing.isPresent()) {
			return existing.get();
		}
		var body = "Order " + orderId + " for " + quantity + " x " + sku + " is confirmed.";
		mail.send(buyerEmail, "Order confirmed", body);
		return deliveries.save(new Delivery(orderId, buyerEmail, sku, quantity, clock.instant()));
	}

	public Delivery get(UUID orderId) {
		return deliveries.findByOrderId(orderId).orElseThrow(() -> new DeliveryNotFoundException(orderId));
	}
}
