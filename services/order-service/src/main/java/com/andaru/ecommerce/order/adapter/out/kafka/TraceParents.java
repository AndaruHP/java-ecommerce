package com.andaru.ecommerce.order.adapter.out.kafka;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import java.util.HashMap;
import java.util.Map;

final class TraceParents {

	private TraceParents() {}

	static String current(Tracer tracer, Propagator propagator) {
		var context = tracer.currentTraceContext().context();
		if (context == null) {
			return null;
		}
		var headers = new HashMap<String, String>();
		propagator.inject(context, headers, (carrier, key, value) -> carrier.put(key, value));
		return headers.get("traceparent");
	}

	static Span follow(Propagator propagator, String traceparent) {
		if (traceparent == null || traceparent.isBlank()) {
			return null;
		}
		return propagator.extract(Map.of("traceparent", traceparent), (carrier, key) -> carrier.get(key))
				.name("outbox.publish")
				.start();
	}
}
