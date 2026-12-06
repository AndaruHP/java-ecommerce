package com.andaru.ecommerce.identity.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Profile {

	private final UUID id;
	private final String keycloakSubject;
	private String displayName;
	private final List<Address> addresses;
	private SellerApplication sellerApplication;

	public static Profile open(String keycloakSubject, String displayName) {
		return new Profile(UUID.randomUUID(), keycloakSubject, displayName, new ArrayList<>(), null);
	}

	public Profile(
			UUID id,
			String keycloakSubject,
			String displayName,
			List<Address> addresses,
			SellerApplication sellerApplication) {
		this.id = Objects.requireNonNull(id, "id");
		if (keycloakSubject == null || keycloakSubject.isBlank()) {
			throw new IllegalArgumentException("keycloakSubject must not be blank");
		}
		this.keycloakSubject = keycloakSubject.trim();
		rename(displayName);
		this.addresses = new ArrayList<>(Objects.requireNonNull(addresses, "addresses"));
		this.sellerApplication = sellerApplication;
	}

	public void rename(String displayName) {
		if (displayName == null || displayName.isBlank()) {
			throw new IllegalArgumentException("displayName must not be blank");
		}
		this.displayName = displayName.trim();
	}

	public Address addAddress(String line1, String city, String postalCode) {
		var address = new Address(UUID.randomUUID(), line1, city, postalCode);
		addresses.add(address);
		return address;
	}

	public void applyAsSeller() {
		if (sellerApplication != null && sellerApplication.status() != SellerStatus.REJECTED) {
			throw new IllegalSellerStateException("seller application already " + sellerApplication.status());
		}
		var id = sellerApplication == null ? UUID.randomUUID() : sellerApplication.id();
		sellerApplication = new SellerApplication(id, SellerStatus.PENDING);
	}

	public void approveSeller() {
		requirePending();
		sellerApplication = new SellerApplication(sellerApplication.id(), SellerStatus.APPROVED);
	}

	public void rejectSeller() {
		requirePending();
		sellerApplication = new SellerApplication(sellerApplication.id(), SellerStatus.REJECTED);
	}

	private void requirePending() {
		if (sellerApplication == null || sellerApplication.status() != SellerStatus.PENDING) {
			throw new IllegalSellerStateException("no pending seller application");
		}
	}

	public UUID id() {
		return id;
	}

	public String keycloakSubject() {
		return keycloakSubject;
	}

	public String displayName() {
		return displayName;
	}

	public List<Address> addresses() {
		return List.copyOf(addresses);
	}

	public SellerApplication sellerApplication() {
		return sellerApplication;
	}
}
