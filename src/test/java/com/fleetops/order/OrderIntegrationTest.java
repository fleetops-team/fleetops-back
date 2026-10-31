package com.fleetops.order;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fleetops.customer.entity.Customer;
import com.fleetops.customer.repository.CustomerRepository;
import com.fleetops.order.repository.OrderRepository;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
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
    private MockMvc mockMvc;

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
            var response = mockMvc.perform(
                MockMvcRequestBuilders.post("/api/orders")
                        .with(user("logistics@fleetops.com")
                                .roles("LOGISTICS_MANAGER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody))
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse();
            assertEquals(201, response.getStatus());
            assertNotNull(response.getContentAsString());

            JsonNode responseJson =
                objectMapper.readTree(response.getContentAsString());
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
