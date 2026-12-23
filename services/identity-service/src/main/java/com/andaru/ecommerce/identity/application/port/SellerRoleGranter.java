package com.andaru.ecommerce.identity.application.port;

public interface SellerRoleGranter {

	void grantSeller(String keycloakSubject);
}
