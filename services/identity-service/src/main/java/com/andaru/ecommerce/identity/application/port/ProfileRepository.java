package com.andaru.ecommerce.identity.application.port;

import com.andaru.ecommerce.identity.domain.Profile;
import com.andaru.ecommerce.identity.domain.SellerStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProfileRepository {

	Profile save(Profile profile);

	Optional<Profile> findByKeycloakSubject(String keycloakSubject);

	Optional<Profile> findBySellerApplicationId(UUID applicationId);

	List<Profile> findBySellerStatus(SellerStatus status);
}
