package com.andaru.ecommerce.admin.application.port;

import com.andaru.ecommerce.admin.domain.SellerApplication;
import java.util.List;
import java.util.UUID;

public interface IdentityAdmin {

	List<SellerApplication> pending(String accessToken);

	SellerApplication approve(UUID id, String accessToken);

	SellerApplication reject(UUID id, String accessToken);
}
