package com.andaru.ecommerce.notification.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.andaru.ecommerce.notification.application.port.DeliveryLog;
import com.andaru.ecommerce.notification.application.port.MailGateway;
import com.andaru.ecommerce.notification.domain.Delivery;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {

	private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");

	@Test
	void confirmSendsMailOnce() {
		var mail = mock(MailGateway.class);
		var log = new MapLog();
		var service = new NotificationService(log, mail, Clock.fixed(T0, ZoneOffset.UTC), "buyer@marketplace.local");
		var orderId = UUID.randomUUID();

		var first = service.confirm(orderId, "MUG-RED", 2);
		var second = service.confirm(orderId, "MUG-RED", 2);

		assertThat(first.sentAt()).isEqualTo(T0);
		assertThat(second.sentAt()).isEqualTo(T0);
		assertThat(service.get(orderId).to()).isEqualTo("buyer@marketplace.local");
		verify(mail, times(1)).send("buyer@marketplace.local", "Order confirmed",
				"Order " + orderId + " for 2 x MUG-RED is confirmed.");
	}

	@Test
	void missingDeliveryThrows() {
		var mail = mock(MailGateway.class);
		var service = new NotificationService(new MapLog(), mail, Clock.fixed(T0, ZoneOffset.UTC), "buyer@marketplace.local");
		org.junit.jupiter.api.Assertions.assertThrows(
				DeliveryNotFoundException.class, () -> service.get(UUID.randomUUID()));
		verifyNoInteractions(mail);
	}

	static final class MapLog implements DeliveryLog {

		private final ConcurrentHashMap<UUID, Delivery> byOrder = new ConcurrentHashMap<>();

		@Override
		public Optional<Delivery> findByOrderId(UUID orderId) {
			return Optional.ofNullable(byOrder.get(orderId));
		}

		@Override
		public Delivery save(Delivery delivery) {
			byOrder.putIfAbsent(delivery.orderId(), delivery);
			return byOrder.get(delivery.orderId());
		}
	}
}
