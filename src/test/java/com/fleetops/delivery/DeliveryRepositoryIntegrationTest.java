
package com.fleetops.delivery;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.fleetops.delivery.repository.DeliveryRepository;

@Testcontainers
@SpringBootTest
class DeliveryRepositoryIntegrationTest {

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

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldDetectDeliveryAssignedToRoute() {
        Long customerId = null;
        Long addressId = null;
        Long orderId = null;
        Long deliveryId = null;
        Long routeId = null;
        Long routeStopId = null;

        try {
            customerId = jdbcTemplate.queryForObject(
                    """
                    INSERT INTO customers (name, email)
                    VALUES ('Delivery Test Customer', 'delivery-route-test@example.com')
                    RETURNING id
                    """,
                    Long.class
            );

            addressId = jdbcTemplate.queryForObject(
                    """
                    INSERT INTO addresses (customer_id, street, city, postal_code, country)
                    VALUES (?, '10 Rue de Test', 'Paris', '75001', 'France')
                    RETURNING id
                    """,
                    Long.class,
                    customerId
            );


            orderId = jdbcTemplate.queryForObject(
                    """
                    INSERT INTO orders (customer_id, status, total_weight)
                    VALUES (?, 'CONFIRMED', 10.0)
                    RETURNING id
                    """,
                    Long.class,
                    customerId
            );

            deliveryId = jdbcTemplate.queryForObject(
                    """
                    INSERT INTO deliveries (order_id, delivery_address_id, status)
                    VALUES (?, ?, 'PENDING')
                    RETURNING id
                    """,
                    Long.class,
                    orderId,
                    addressId
            );

            assertFalse(deliveryRepository.existsInRoute(deliveryId));

            routeId = jdbcTemplate.queryForObject(
                    """
                    INSERT INTO routes (route_date)
                    VALUES (CURRENT_DATE)
                    RETURNING id
                    """,
                    Long.class
            );

            routeStopId = jdbcTemplate.queryForObject(
                    """
                    INSERT INTO route_stops (route_id, delivery_id, stop_order)
                    VALUES (?, ?, 1)
                    RETURNING id
                    """,
                    Long.class,
                    routeId,
                    deliveryId
            );

            assertTrue(deliveryRepository.existsInRoute(deliveryId));

            jdbcTemplate.update(
                    "DELETE FROM route_stops WHERE id = ?",
                    routeStopId
            );
            routeStopId = null;

            assertFalse(deliveryRepository.existsInRoute(deliveryId));

        } finally {
            if (routeStopId != null) {
                jdbcTemplate.update(
                        "DELETE FROM route_stops WHERE id = ?",
                        routeStopId
                );
            }

            if (routeId != null) {
                jdbcTemplate.update(
                        "DELETE FROM routes WHERE id = ?",
                        routeId
                );
            }

            if (deliveryId != null) {
                jdbcTemplate.update(
                        "DELETE FROM deliveries WHERE id = ?",
                        deliveryId
                );
            }

            if (orderId != null) {
                jdbcTemplate.update(
                        "DELETE FROM orders WHERE id = ?",
                        orderId
                );
            }

            if (addressId != null) {
                jdbcTemplate.update(
                        "DELETE FROM addresses WHERE id = ?",
                        addressId
                );
            }

            if (customerId != null) {
                jdbcTemplate.update(
                        "DELETE FROM customers WHERE id = ?",
                        customerId
                );
            }
        }
    }
}
