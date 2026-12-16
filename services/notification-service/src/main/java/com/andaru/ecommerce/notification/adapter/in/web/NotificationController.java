package com.andaru.ecommerce.notification.adapter.in.web;

import com.andaru.ecommerce.notification.application.NotificationService;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/notifications", version = "1.0")
public class NotificationController {

	private final NotificationService notifications;

	public NotificationController(NotificationService notifications) {
		this.notifications = notifications;
	}

	@GetMapping("/deliveries/{orderId}")
	@PreAuthorize("hasRole('service')")
	public DeliveryResponse get(@PathVariable UUID orderId) {
		return DeliveryResponse.from(notifications.get(orderId));
	}
}
