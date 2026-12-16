package com.andaru.ecommerce.order.adapter.out.kafka;

interface SchemaRegistry {

	int register(String subject, String schema);

	String schemaById(int id);
}
