package com.andaru.ecommerce.search.adapter.in.web;

import com.andaru.ecommerce.search.application.SearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/search", version = "1.0")
public class SearchController {

	private final SearchService search;

	public SearchController(SearchService search) {
		this.search = search;
	}

	@GetMapping
	public SearchResponse query(
			@RequestParam(required = false) String q, @RequestParam(required = false) String sellerId) {
		return SearchResponse.from(search.search(q, sellerId));
	}
}
