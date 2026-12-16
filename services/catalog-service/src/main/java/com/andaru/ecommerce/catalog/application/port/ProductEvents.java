package com.andaru.ecommerce.catalog.application.port;

import com.andaru.ecommerce.catalog.domain.Product;

public interface ProductEvents {

	void changed(Product product);
}
