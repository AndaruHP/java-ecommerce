package com.andaru.ecommerce.recommendation.adapter.in.web;

import com.andaru.ecommerce.recommendation.application.RecommendationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/recommendations", version = "1.0")
public class RecommendationController {

	private final RecommendationService recommendations;

	public RecommendationController(RecommendationService recommendations) {
		this.recommendations = recommendations;
	}

	@GetMapping("/trending")
	public RecommendationResponse trending() {
		return RecommendationResponse.from(recommendations.trending());
	}

	@GetMapping("/bought-together")
	public RecommendationResponse boughtTogether(@RequestParam String sku) {
		return RecommendationResponse.from(recommendations.boughtTogether(sku));
	}

	@GetMapping("/similar")
	public RecommendationResponse similar(@RequestParam String sku) {
		return RecommendationResponse.from(recommendations.similar(sku));
	}
}
