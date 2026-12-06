package com.example.inventory;

import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(InventoryApiIntegrationTest.FailingEndpoint.class)
class InventoryApiIntegrationTest {

    @Autowired
    RestTestClient client;

    @Autowired
    MeterRegistry meterRegistry;

    @Test
    void importThenQueryOverRealHttp() {
        client.post().uri("/api/stock/import")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"items": [
                          {"sku": "BOLT-M8", "warehouse": "LHR-1", "quantity": 120},
                          {"sku": "NUT-M8", "warehouse": "LHR-1", "quantity": 8}
                        ]}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.written").isEqualTo(2)
                .jsonPath("$.source").isEqualTo("inventory-service");

        // The embedded Tomcat accepts QUERY; the body selects the results.
        client.method(HttpMethod.QUERY).uri("/api/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"warehouse": "LHR-1", "minQuantity": 10}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].sku").isEqualTo("BOLT-M8");
    }

    @Test
    void handledServerErrorIsRecordedOnTheObservation() {
        client.get().uri("/test/failure")
                .exchange()
                .expectStatus().isEqualTo(500)
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.detail").doesNotExist();

        // Spring Framework 7.1 records the exception on the HTTP server observation
        // even though it was rendered as a problem detail, so "error" is no longer "none".
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(meterRegistry.find("http.server.requests")
                        .tag("uri", "/test/failure")
                        .tag("error", "IllegalStateException")
                        .timer())
                        .isNotNull());
    }

    /** A test-only endpoint that fails the way an unexpected bug would. */
    @RestController
    static class FailingEndpoint {

        @GetMapping("/test/failure")
        String fail() {
            throw new IllegalStateException("Ledger at https://ledger.internal:8443 refused");
        }
    }
}
