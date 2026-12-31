package com.andaru.ecommerce.search.adapter.out.catalog;

import com.andaru.ecommerce.search.application.SearchService;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@ConditionalOnProperty(name = "search.catalog.sync", havingValue = "true", matchIfMissing = true)
class CatalogBackfill implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(CatalogBackfill.class);

	private final SearchService search;
	private final JsonMapper json;
	private final URI catalog;
	private final HttpClient http = HttpClient.newHttpClient();

	CatalogBackfill(
			SearchService search, JsonMapper json, @Value("${search.catalog.uri}") String catalogUri) {
		this.search = search;
		this.json = json;
		this.catalog = URI.create(catalogUri.endsWith("/") ? catalogUri : catalogUri + "/");
	}

	@Override
	public void run(ApplicationArguments args) {
		try {
			var indexed = 0;
			var page = 0;
			while (true) {
				var body = get("api/1.0/products?page=" + page + "&size=100");
				var slice = json.readValue(body, ProductPage.class);
				var items = slice.items() == null ? List.<ProductView>of() : slice.items();
				for (var product : items) {
					var skus = product.skus() == null
							? List.<String>of()
							: product.skus().stream().map(SkuView::code).toList();
					search.accept(product.id(), product.name(), product.sellerId(), skus, product.hidden());
					indexed++;
				}
				if (items.isEmpty() || indexed >= slice.totalElements()) {
					break;
				}
				page++;
			}
			log.info("Indexed {} catalog products into search", indexed);
		} catch (RuntimeException exception) {
			log.warn("Catalog search backfill skipped: {}", exception.getMessage());
		}
	}

	private String get(String path) {
		try {
			var response = http.send(
					HttpRequest.newBuilder(catalog.resolve(path)).GET().build(),
					HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() >= 300) {
				throw new IllegalStateException("catalog returned " + response.statusCode());
			}
			return response.body();
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("catalog call failed", exception);
		} catch (java.io.IOException exception) {
			throw new IllegalStateException("catalog call failed", exception);
		}
	}

	record ProductPage(List<ProductView> items, int page, int size, long totalElements) {}

	record ProductView(UUID id, String name, String sellerId, boolean hidden, List<SkuView> skus) {}

	record SkuView(String code) {}
}
