package com.andaru.ecommerce.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@EnabledIfEnvironmentVariable(named = "E2E_CHECKOUT", matches = "true")
class CheckoutE2ETest {

    @Test
    void unauthenticatedCartAndOrderAreRejectedAtTheGateway() throws Exception {
        var client =
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var cart = client.send(
                HttpRequest.newBuilder(URI.create("http://localhost:8080/api/1.0/cart/items"))
                        .timeout(Duration.ofSeconds(10))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString("{\"sku\":\"MUG-RED\",\"quantity\":1}"))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(401, cart.statusCode());
        var order = client.send(
                HttpRequest.newBuilder(URI.create("http://localhost:8080/api/1.0/orders"))
                        .timeout(Duration.ofSeconds(10))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString("{}"))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(401, order.statusCode());
    }
}
