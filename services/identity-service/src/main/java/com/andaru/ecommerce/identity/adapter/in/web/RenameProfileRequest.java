package com.andaru.ecommerce.identity.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record RenameProfileRequest(@NotBlank @Size(max = 200) String displayName) {}
