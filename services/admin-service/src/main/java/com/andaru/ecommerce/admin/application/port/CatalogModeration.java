package com.andaru.ecommerce.admin.application.port;

import java.util.UUID;

public interface CatalogModeration {

	void hide(UUID productId, String accessToken);

	void unhide(UUID productId, String accessToken);
}
