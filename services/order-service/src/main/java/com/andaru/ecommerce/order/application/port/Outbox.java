package com.andaru.ecommerce.order.application.port;

import java.util.List;
import java.util.UUID;

public interface Outbox {

	record Message(UUID id, String topic, String key, String payload, String traceparent) {}

	void enqueue(String topic, String key, String payload, String traceparent);

	List<Message> claimUnpublished(int batch);

	void markPublished(UUID id);
}
