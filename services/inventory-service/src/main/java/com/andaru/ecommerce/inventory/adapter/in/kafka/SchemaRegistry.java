package com.andaru.ecommerce.inventory.adapter.in.kafka;

interface SchemaRegistry {

	int register(String subject, String schema);

	String schemaById(int id);
}
