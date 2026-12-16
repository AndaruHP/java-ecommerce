package com.andaru.ecommerce.gateway;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class K6ScriptsTest {

    @Test
    void browseSearchAndRecommendationsAreCovered() throws Exception {
        var browse = Files.readString(k6("browse.js"));
        assertTrue(browse.contains("export const options"));
        assertTrue(browse.contains("/api/1.0/products"));
        assertTrue(browse.contains("/api/1.0/search"));
        assertTrue(browse.contains("/api/1.0/recommendations/trending"));
    }

    @Test
    void checkoutUsesCartThenIdempotentOrder() throws Exception {
        var checkout = Files.readString(k6("checkout.js"));
        assertTrue(checkout.contains("/api/1.0/cart/items"));
        assertTrue(checkout.contains("/api/1.0/orders"));
        assertTrue(checkout.contains("Idempotency-Key"));
    }

    @Test
    void flashSaleContendsOnOneSku() throws Exception {
        var flash = Files.readString(k6("flash-sale.js"));
        assertTrue(flash.contains("/api/1.0/stock/"));
        assertTrue(flash.contains("/reserve"));
        assertTrue(flash.contains("shared-iterations"));
        assertTrue(flash.contains("409"));
    }

    private static Path k6(String file) {
        var fromModule = Path.of("..", "..", "load", "k6", file);
        if (Files.isRegularFile(fromModule)) {
            return fromModule;
        }
        return Path.of("load", "k6", file);
    }
}
