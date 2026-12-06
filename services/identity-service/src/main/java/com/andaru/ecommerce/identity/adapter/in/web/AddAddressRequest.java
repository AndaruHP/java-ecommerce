package com.andaru.ecommerce.identity.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record AddAddressRequest(
		@NotBlank @Size(max = 200) String line1,
		@NotBlank @Size(max = 100) String city,
		@NotBlank @Size(max = 20) String postalCode) {}
