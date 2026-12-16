package com.andaru.ecommerce.gateway;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.micrometer.tracing.Tracer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;

@SpringBootTest(
        properties = {
            "gateway.rate-limit.redis=false",
            "spring.cloud.gateway.server.webflux.redis.enabled=false",
            "spring.autoconfigure.exclude="
                    + "org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration,"
                    + "org.springframework.boot.data.redis.autoconfigure.DataRedisReactiveAutoConfiguration,"
                    + "org.springframework.boot.data.redis.autoconfigure.DataRedisRepositoriesAutoConfiguration,"
                    + "org.springframework.boot.data.redis.autoconfigure.health.DataRedisHealthContributorAutoConfiguration"
        })
@Import(GatewayRoutingTest.TestJwt.class)
@ExtendWith(OutputCaptureExtension.class)
class StructuredLoggingTest {

    private static final Logger log = LoggerFactory.getLogger(StructuredLoggingTest.class);

    @Autowired
    Tracer tracer;

    @Test
    void jsonLineCarriesTraceId(CapturedOutput output) {
        var span = tracer.nextSpan().name("m24-log").start();
        try (var ignored = tracer.withSpan(span)) {
            log.info("m24-trace-check");
        } finally {
            span.end();
        }
        var line = output.getOut()
                .lines()
                .filter(candidate -> candidate.contains("m24-trace-check"))
                .findFirst()
                .orElse("");
        assertTrue(line.trim().startsWith("{"), line);
        assertTrue(line.contains(span.context().traceId()), line);
    }
}
