package com.andaru.ecommerce.inventory.adapter.in.kafka;

import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
class KafkaRetryConfig {

	static final String DLT_SUFFIX = ".dlt";

	@Bean
	CommonErrorHandler orderPlacedErrorHandler(KafkaTemplate<String, OrderPlacedMessage> kafka) {
		var recoverer = new DeadLetterPublishingRecoverer(
				kafka, (record, exception) -> new TopicPartition(record.topic() + DLT_SUFFIX, -1));
		return new DefaultErrorHandler(recoverer, new FixedBackOff(100L, 2L));
	}
}
