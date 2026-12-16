package com.andaru.ecommerce.admin.domain;

import java.util.UUID;

public record SellerApplication(UUID id, String displayName, UUID sellerApplicationId, String sellerStatus) {}
