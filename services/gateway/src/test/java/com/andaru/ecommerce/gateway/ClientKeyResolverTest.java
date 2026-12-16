package com.andaru.ecommerce.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetSocketAddress;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import reactor.core.publisher.Mono;

class ClientKeyResolverTest {

    private final ClientKeyResolver keys = new ClientKeyResolver();

    @Test
    void fallsBackToRemoteIp() {
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/1.0/products")
                .remoteAddress(new InetSocketAddress("203.0.113.8", 4321))
                .build());
        assertEquals("203.0.113.8", keys.resolve(exchange).block());
    }

    @Test
    void prefersJwtSubject() {
        var jwt = Jwt.withTokenValue("t")
                .header("alg", "none")
                .subject("user-sub")
                .claim("preferred_username", "alice")
                .build();
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/1.0/cart")
                        .remoteAddress(new InetSocketAddress("203.0.113.8", 4321))
                        .build())
                .mutate()
                .principal(Mono.just(new JwtAuthenticationToken(jwt)))
                .build();
        assertEquals("user-sub", keys.resolve(exchange).block());
    }
}
