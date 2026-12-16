package com.andaru.ecommerce.review.adapter.in.web;

import com.andaru.ecommerce.review.application.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/reviews", version = "1.0")
public class ReviewController {

	private final ReviewService reviews;

	public ReviewController(ReviewService reviews) {
		this.reviews = reviews;
	}

	@PostMapping
	@PreAuthorize("hasRole('customer')")
	public ResponseEntity<ReviewResponse> create(
			@Valid @RequestBody CreateReviewRequest request, @AuthenticationPrincipal Jwt jwt) {
		var created = reviews.create(request.orderId(), jwt.getSubject(), request.rating(), request.comment());
		return ResponseEntity.status(HttpStatus.CREATED).body(ReviewResponse.from(created));
	}

	@GetMapping
	public List<ReviewResponse> list(@RequestParam String sku) {
		return reviews.listBySku(sku).stream().map(ReviewResponse::from).toList();
	}
}
