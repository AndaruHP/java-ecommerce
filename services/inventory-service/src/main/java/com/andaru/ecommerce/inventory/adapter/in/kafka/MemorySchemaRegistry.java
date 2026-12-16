package com.andaru.ecommerce.inventory.adapter.in.kafka;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.avro.Schema;
import org.apache.avro.SchemaCompatibility;

final class MemorySchemaRegistry implements SchemaRegistry {

	private final ConcurrentHashMap<Integer, String> byId = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<String, List<Integer>> versions = new ConcurrentHashMap<>();
	private final AtomicInteger nextId = new AtomicInteger(1);

	@Override
	public synchronized int register(String subject, String schema) {
		var incoming = new Schema.Parser().parse(schema);
		var canonical = incoming.toString();
		var existing = versions.getOrDefault(subject, List.of());
		if (!existing.isEmpty()) {
			var latest = new Schema.Parser().parse(byId.get(existing.getLast()));
			if (latest.equals(incoming)) {
				return existing.getLast();
			}
			var result = SchemaCompatibility.checkReaderWriterCompatibility(incoming, latest);
			if (result.getType() != SchemaCompatibility.SchemaCompatibilityType.COMPATIBLE) {
				throw new IncompatibleSchemaException(
						"BACKWARD rejected for " + subject + ": " + result);
			}
		}
		var id = nextId.getAndIncrement();
		byId.put(id, canonical);
		versions.computeIfAbsent(subject, key -> new ArrayList<>()).add(id);
		return id;
	}

	@Override
	public String schemaById(int id) {
		var schema = byId.get(id);
		if (schema == null) {
			throw new IllegalArgumentException("unknown schema id " + id);
		}
		return schema;
	}
}
