package com.andaru.ecommerce.order.application.port;

import com.andaru.ecommerce.order.domain.Order;

public interface OrderEventPublisher {

	void orderPlaced(Order order);

	void orderConfirmed(Order order);
}
