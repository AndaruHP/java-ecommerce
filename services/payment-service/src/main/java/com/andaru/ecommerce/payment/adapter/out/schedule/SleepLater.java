package com.andaru.ecommerce.payment.adapter.out.schedule;

import com.andaru.ecommerce.payment.application.port.Later;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class SleepLater implements Later {

	private final Duration delay;

	SleepLater(@Value("${payment.delay}") Duration delay) {
		this.delay = delay;
	}

	@Override
	public void afterDelay(Runnable task) {
		Thread.ofVirtual().start(() -> {
			try {
				Thread.sleep(delay);
				task.run();
			} catch (InterruptedException interrupted) {
				Thread.currentThread().interrupt();
			}
		});
	}
}
