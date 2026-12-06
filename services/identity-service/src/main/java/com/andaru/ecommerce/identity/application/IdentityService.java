package com.andaru.ecommerce.identity.application;

import com.andaru.ecommerce.identity.application.port.ProfileRepository;
import com.andaru.ecommerce.identity.domain.Address;
import com.andaru.ecommerce.identity.domain.Profile;
import com.andaru.ecommerce.identity.domain.SellerStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IdentityService {

	private final ProfileRepository profiles;

	public IdentityService(ProfileRepository profiles) {
		this.profiles = profiles;
	}

	@Transactional
	public Profile me(String keycloakSubject, String displayName) {
		return profiles
				.findByKeycloakSubject(keycloakSubject)
				.orElseGet(() -> profiles.save(Profile.open(keycloakSubject, fallbackName(displayName, keycloakSubject))));
	}

	@Transactional
	public Profile rename(String keycloakSubject, String displayName) {
		var profile = me(keycloakSubject, displayName);
		profile.rename(displayName);
		return profiles.save(profile);
	}

	@Transactional
	public Address addAddress(String keycloakSubject, String line1, String city, String postalCode) {
		var profile = me(keycloakSubject, keycloakSubject);
		var address = profile.addAddress(line1, city, postalCode);
		profiles.save(profile);
		return address;
	}

	@Transactional
	public Profile applyAsSeller(String keycloakSubject) {
		var profile = me(keycloakSubject, keycloakSubject);
		profile.applyAsSeller();
		return profiles.save(profile);
	}

	@Transactional(readOnly = true)
	public List<Profile> pendingSellers() {
		return profiles.findBySellerStatus(SellerStatus.PENDING);
	}

	@Transactional
	public Profile approve(UUID applicationId) {
		var profile = profiles
				.findBySellerApplicationId(applicationId)
				.orElseThrow(() -> new SellerApplicationNotFoundException(applicationId));
		profile.approveSeller();
		return profiles.save(profile);
	}

	@Transactional
	public Profile reject(UUID applicationId) {
		var profile = profiles
				.findBySellerApplicationId(applicationId)
				.orElseThrow(() -> new SellerApplicationNotFoundException(applicationId));
		profile.rejectSeller();
		return profiles.save(profile);
	}

	private static String fallbackName(String displayName, String keycloakSubject) {
		if (displayName == null || displayName.isBlank()) {
			return keycloakSubject;
		}
		return displayName;
	}
}
