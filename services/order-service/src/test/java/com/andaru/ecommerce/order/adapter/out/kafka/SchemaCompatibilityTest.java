package com.andaru.ecommerce.order.adapter.out.kafka;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class SchemaCompatibilityTest {

	private static final String V1 =
			"""
			{"type":"record","name":"OrderPlaced","namespace":"com.andaru.ecommerce.events","fields":[
			{"name":"orderId","type":"string"},
			{"name":"sku","type":"string"},
			{"name":"quantity","type":"int"}]}
			""";
	private static final String V2_OPTIONAL =
			"""
			{"type":"record","name":"OrderPlaced","namespace":"com.andaru.ecommerce.events","fields":[
			{"name":"orderId","type":"string"},
			{"name":"sku","type":"string"},
			{"name":"quantity","type":"int"},
			{"name":"source","type":["null","string"],"default":null}]}
			""";
	private static final String V2_REQUIRED =
			"""
			{"type":"record","name":"OrderPlaced","namespace":"com.andaru.ecommerce.events","fields":[
			{"name":"orderId","type":"string"},
			{"name":"sku","type":"string"},
			{"name":"quantity","type":"int"},
			{"name":"currency","type":"string"}]}
			""";

	@Test
	void addingOptionalFieldIsBackwardCompatible() {
		var registry = new MemorySchemaRegistry();
		registry.register(OrderPlacedAvro.SUBJECT, V1);
		assertDoesNotThrow(() -> registry.register(OrderPlacedAvro.SUBJECT, V2_OPTIONAL));
	}

	@Test
	void addingRequiredFieldIsRejected() {
		var registry = new MemorySchemaRegistry();
		registry.register(OrderPlacedAvro.SUBJECT, V1);
		assertThrows(IncompatibleSchemaException.class, () -> registry.register(OrderPlacedAvro.SUBJECT, V2_REQUIRED));
	}

	@Test
	void wireRoundTripPreservesFields() {
		var avro = new OrderPlacedAvro(new MemorySchemaRegistry());
		var original = new OrderPlacedMessage(UUID.fromString("00000000-0000-4000-8000-000000000001"), "MUG-RED", 2);
		var decoded = avro.decode(avro.encode(original));
		assertEquals(original, decoded);
		assertTrue(avro.encode(original)[0] == 0);
	}
}
