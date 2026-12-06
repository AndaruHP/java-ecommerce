package com.andaru.ecommerce.inventory.adapter.in.kafka;

import java.util.UUID;

public record OrderPlacedMessage(UUID orderId, String sku, int quantity) {}
