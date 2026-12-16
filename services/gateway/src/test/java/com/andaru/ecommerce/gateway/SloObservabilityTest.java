package com.andaru.ecommerce.gateway;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class SloObservabilityTest {

    @Test
    void prometheusLoadsAlertRules() throws Exception {
        var prometheus = Files.readString(obs("prometheus.yml"));
        assertTrue(prometheus.contains("rule_files:"));
        assertTrue(prometheus.contains("/etc/prometheus/alerts.yml"));
        var alerts = Files.readString(obs("prometheus-alerts.yml"));
        assertTrue(alerts.contains("HighErrorRate"));
        assertTrue(alerts.contains("SlowP95"));
        assertTrue(alerts.contains("KafkaConsumerLag"));
        assertTrue(alerts.contains("http_server_requests_seconds"));
    }

    @Test
    void sloDashboardHasP99ThroughputAndLag() throws Exception {
        var dashboard = Files.readString(obs("grafana/provisioning/dashboards/json/slo.json"));
        assertTrue(dashboard.contains("histogram_quantile(0.99"));
        assertTrue(dashboard.contains("histogram_quantile(0.95"));
        assertTrue(dashboard.contains("http_server_requests_seconds_count"));
        assertTrue(dashboard.contains("kafka_consumer_fetch_manager_records_lag"));
        assertTrue(dashboard.contains("SERVER_ERROR"));
    }

    private static Path obs(String relative) {
        var fromModule = Path.of("..", "..", "deploy", "observability").resolve(relative);
        if (Files.isRegularFile(fromModule)) {
            return fromModule;
        }
        return Path.of("deploy", "observability").resolve(relative);
    }
}
