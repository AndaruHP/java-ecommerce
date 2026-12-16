package com.andaru.ecommerce.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class RateLimitConfig {

    @Bean
    @ConditionalOnProperty(name = "gateway.rate-limit.redis", havingValue = "true")
    RedisRateLimiter redisRateLimiter(
            @Value("${gateway.rate-limit.replenish-rate:20}") int replenishRate,
            @Value("${gateway.rate-limit.burst-capacity:40}") long burstCapacity) {
        return new RedisRateLimiter(replenishRate, burstCapacity, 1);
    }
}
