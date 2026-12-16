package com.andaru.ecommerce.search.adapter.out.opensearch;

import com.andaru.ecommerce.search.application.port.ProductIndex;
import com.andaru.ecommerce.search.domain.IndexedProduct;
import com.andaru.ecommerce.search.domain.SearchPage;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@ConditionalOnProperty(name = "search.index.opensearch", havingValue = "true", matchIfMissing = true)
class OpenSearchProductIndex implements ProductIndex {

	private static final String INDEX = "products";

	private final HttpClient http = HttpClient.newHttpClient();
	private final JsonMapper json;
	private final URI base;

	OpenSearchProductIndex(JsonMapper json, @Value("${search.opensearch.uri}") String baseUri) {
		this.json = json;
		this.base = URI.create(baseUri.endsWith("/") ? baseUri : baseUri + "/");
	}

	@Override
	public void put(IndexedProduct product) {
		ensureIndex();
		var body = json.writeValueAsString(Document.from(product));
		var response = send(HttpRequest.newBuilder(base.resolve(INDEX + "/_doc/" + product.id() + "?refresh=true"))
				.header("Content-Type", "application/json")
				.PUT(HttpRequest.BodyPublishers.ofString(body))
				.build());
		if (response.statusCode() >= 300) {
			throw new IllegalStateException("opensearch index failed: " + response.statusCode());
		}
	}

	@Override
	public SearchPage search(String query, String sellerId) {
		var response = send(HttpRequest.newBuilder(base.resolve(INDEX + "/_search"))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(searchBody(query, sellerId))))
				.build());
		if (response.statusCode() == 404) {
			return SearchPage.empty();
		}
		if (response.statusCode() >= 300) {
			throw new IllegalStateException("opensearch search failed: " + response.statusCode());
		}
		return json.readValue(response.body(), SearchResponse.class).toPage();
	}

	private void ensureIndex() {
		var exists = send(HttpRequest.newBuilder(base.resolve(INDEX)).GET().build());
		if (exists.statusCode() == 200) {
			return;
		}
		var mapping = Map.of(
				"mappings",
				Map.of(
						"properties",
						Map.of(
								"id", Map.of("type", "keyword"),
								"name",
								Map.of("type", "text", "fields", Map.of("keyword", Map.of("type", "keyword"))),
								"sellerId", Map.of("type", "keyword"),
								"skus", Map.of("type", "keyword"),
								"hidden", Map.of("type", "boolean"))));
		send(HttpRequest.newBuilder(base.resolve(INDEX))
				.header("Content-Type", "application/json")
				.PUT(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(mapping)))
				.build());
	}

	private static Map<String, Object> searchBody(String query, String sellerId) {
		var bool = new java.util.LinkedHashMap<String, Object>();
		if (query != null && !query.isBlank()) {
			bool.put(
					"must",
					List.of(Map.of("multi_match", Map.of("query", query, "fields", List.of("name", "skus")))));
		} else {
			bool.put("must", List.of(Map.of("match_all", Map.of())));
		}
		var filters = new java.util.ArrayList<Map<String, Object>>();
		filters.add(Map.of("term", Map.of("hidden", false)));
		if (sellerId != null && !sellerId.isBlank()) {
			filters.add(Map.of("term", Map.of("sellerId", sellerId)));
		}
		bool.put("filter", filters);
		return Map.of(
				"query",
				Map.of("bool", bool),
				"sort",
				List.of(Map.of("name.keyword", Map.of("order", "asc", "unmapped_type", "keyword"))),
				"aggs",
				Map.of("sellers", Map.of("terms", Map.of("field", "sellerId"))));
	}

	private HttpResponse<String> send(HttpRequest request) {
		try {
			return http.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("opensearch call failed", exception);
		} catch (IOException exception) {
			throw new IllegalStateException("opensearch call failed", exception);
		}
	}

	record Document(UUID id, String name, String sellerId, List<String> skus, boolean hidden) {

		static Document from(IndexedProduct product) {
			return new Document(product.id(), product.name(), product.sellerId(), product.skus(), product.hidden());
		}
	}

	record SearchResponse(Hits hits, Map<String, Aggregation> aggregations) {

		SearchPage toPage() {
			var items = hits == null || hits.hits() == null
					? List.<IndexedProduct>of()
					: hits.hits().stream()
							.map(Hit::source)
							.filter(doc -> doc != null)
							.map(doc -> new IndexedProduct(doc.id(), doc.name(), doc.sellerId(), doc.skus(), doc.hidden()))
							.toList();
			var sellers = aggregations == null || aggregations.get("sellers") == null
					? List.<SearchPage.Facet>of()
					: aggregations.get("sellers").buckets().stream()
							.map(bucket -> new SearchPage.Facet(bucket.key(), bucket.doc_count()))
							.toList();
			return new SearchPage(items, sellers);
		}
	}

	record Hits(List<Hit> hits) {}

	record Hit(@JsonProperty("_source") Document source) {}

	record Aggregation(List<Bucket> buckets) {}

	record Bucket(String key, long doc_count) {}
}
