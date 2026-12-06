package com.andaru.ecommerce.order.adapter.out.kafka;

import java.util.UUID;

record OrderPlacedMessage(UUID orderId, String sku, int quantity) {}
