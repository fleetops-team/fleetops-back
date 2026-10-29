package com.fleetops.order;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fleetops.customer.entity.Customer;
import com.fleetops.customer.repository.CustomerRepository;
import com.fleetops.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:15-alpine")
                    .withDatabaseName("fleetops_test")
                    .withUsername("fleetops")
                    .withPassword("fleetops")
                    .withInitScript("schema.sql");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateOrderThroughHttpAndPersistItInDatabase() throws Exception {
        Customer customer = customerRepository.save(
                new Customer(
                        "Integration Test Customer",
                        "integration-test@example.com",
                        "0600000000"
                )
        );

        Long orderId = null;

        try {
            Map<String, Object> requestBody = Map.of(
                    "customerId", customer.getId(),
                    "totalWeight", new BigDecimal("12.50")
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            ResponseEntity<String> response = restTemplate.exchange(
                    "http://localhost:" + port + "/api/orders",
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    String.class
            );

            assertEquals(201, response.getStatusCode().value());
            assertNotNull(response.getBody());

            JsonNode responseJson = objectMapper.readTree(response.getBody());

            assertTrue(responseJson.hasNonNull("id"));
            assertEquals(customer.getId(), responseJson.get("customerId").asLong());
            assertEquals(
                    "Integration Test Customer",
                    responseJson.get("customerName").asText()
            );
            assertEquals("PENDING", responseJson.get("status").asText());

            assertEquals(
                    0,
                    new BigDecimal(responseJson.get("totalWeight").asText())
                            .compareTo(new BigDecimal("12.50"))
            );

            orderId = responseJson.get("id").asLong();
            assertTrue(orderRepository.findById(orderId).isPresent());

        } finally {
            if (orderId != null) {
                orderRepository.deleteById(orderId);
            }
            customerRepository.deleteById(customer.getId());
        }
    }
}
