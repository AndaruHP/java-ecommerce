package com.andaru.ecommerce.gateway;

import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.ratelimit.RateLimiter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
class RateLimitFilter implements GlobalFilter, Ordered {

    private static final byte[] BODY =
            """
			{"type":"about:blank","title":"Too Many Requests","status":429,"detail":"Rate limit exceeded"}
			"""
                    .getBytes(StandardCharsets.UTF_8);

    private final ObjectProvider<RateLimiter<?>> limiter;
    private final ClientKeyResolver keys;

    RateLimitFilter(ObjectProvider<RateLimiter<?>> limiter, ClientKeyResolver keys) {
        this.limiter = limiter;
        this.keys = keys;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        var rateLimiter = limiter.getIfAvailable();
        if (rateLimiter == null || skip(exchange)) {
            return chain.filter(exchange);
        }
        return keys.resolve(exchange)
                .defaultIfEmpty("unknown")
                .flatMap(key -> rateLimiter.isAllowed("api", key))
                .flatMap(response -> {
                    response.getHeaders()
                            .forEach((name, value) ->
                                    exchange.getResponse().getHeaders().set(name, value));
                    if (!response.isAllowed()) {
                        return deny(exchange);
                    }
                    return chain.filter(exchange);
                });
    }

    private static boolean skip(ServerWebExchange exchange) {
        var path = exchange.getRequest().getURI().getPath();
        return HttpMethod.OPTIONS.equals(exchange.getRequest().getMethod()) || path.startsWith("/actuator");
    }

    private static Mono<Void> deny(ServerWebExchange exchange) {
        var response = exchange.getResponse();
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_PROBLEM_JSON);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(BODY)));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1000;
    }
}
