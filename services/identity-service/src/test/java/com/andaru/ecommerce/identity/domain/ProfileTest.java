package com.andaru.ecommerce.identity.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ProfileTest {

	@Test
	void applyThenApprove() {
		var profile = Profile.open("sub-1", "Alice");
		profile.applyAsSeller();
		assertEquals(SellerStatus.PENDING, profile.sellerApplication().status());
		profile.approveSeller();
		assertEquals(SellerStatus.APPROVED, profile.sellerApplication().status());
	}

	@Test
	void cannotApplyTwiceWhilePending() {
		var profile = Profile.open("sub-1", "Alice");
		profile.applyAsSeller();
		assertThrows(IllegalSellerStateException.class, profile::applyAsSeller);
	}

	@Test
	void rejectedCanApplyAgain() {
		var profile = Profile.open("sub-1", "Alice");
		profile.applyAsSeller();
		profile.rejectSeller();
		profile.applyAsSeller();
		assertEquals(SellerStatus.PENDING, profile.sellerApplication().status());
	}
}
