package com.andaru.ecommerce.inventory.adapter.in.kafka;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericDatumReader;
import org.apache.avro.generic.GenericDatumWriter;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.io.EncoderFactory;

final class OrderPlacedAvro {

	static final String SUBJECT = "order.order.placed.v1-value";
	private static final byte MAGIC = 0;

	private final SchemaRegistry registry;
	private final Schema readerSchema;

	OrderPlacedAvro(SchemaRegistry registry) {
		this.registry = registry;
		this.readerSchema = loadSchema();
	}

	byte[] encode(OrderPlacedMessage message) {
		var id = registry.register(SUBJECT, readerSchema.toString());
		var record = new GenericData.Record(readerSchema);
		record.put("orderId", message.orderId().toString());
		record.put("sku", message.sku());
		record.put("quantity", message.quantity());
		try {
			var out = new ByteArrayOutputStream();
			out.write(MAGIC);
			out.write(ByteBuffer.allocate(4).putInt(id).array());
			var encoder = EncoderFactory.get().binaryEncoder(out, null);
			new GenericDatumWriter<GenericRecord>(readerSchema).write(record, encoder);
			encoder.flush();
			return out.toByteArray();
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
	}

	OrderPlacedMessage decode(byte[] wire) {
		if (wire == null || wire.length < 5 || wire[0] != MAGIC) {
			throw new IllegalArgumentException("not Confluent Avro wire format");
		}
		var buffer = ByteBuffer.wrap(wire);
		buffer.get();
		var schemaId = buffer.getInt();
		var writerSchema = new Schema.Parser().parse(registry.schemaById(schemaId));
		var decoder = DecoderFactory.get().binaryDecoder(wire, 5, wire.length - 5, null);
		try {
			GenericRecord record = new GenericDatumReader<GenericRecord>(writerSchema, readerSchema).read(null, decoder);
			return new OrderPlacedMessage(
					UUID.fromString(record.get("orderId").toString()),
					record.get("sku").toString(),
					(Integer) record.get("quantity"));
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
	}

	private static Schema loadSchema() {
		try (InputStream stream = OrderPlacedAvro.class.getResourceAsStream("/avro/order-placed.avsc")) {
			if (stream == null) {
				throw new IllegalStateException("missing classpath resource /avro/order-placed.avsc");
			}
			return new Schema.Parser().parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
	}
}
