package com.andaru.ecommerce.order.application.port;

import com.andaru.ecommerce.order.domain.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

	Order save(Order order);

	Optional<Order> findById(UUID id);

	List<Order> findByBuyerId(String buyerId);

	List<Order> findBySellerId(String sellerId);
}
