
package com.fleetops.incident;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fleetops.incident.repository.IncidentRepository;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc

class IncidentIntegrationTest {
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
    private MockMvc mockMvc;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateIncidentThroughHttpAndPersistItInDatabase()
            throws Exception {

        // Create a route in the isolated test database.
        Long routeId = jdbcTemplate.queryForObject(
                "INSERT INTO routes (route_date) VALUES (?) RETURNING id",
                Long.class,
                LocalDate.now()
        );

        Long incidentId = null;

        try {
            String requestBody = """
                    {
                      "routeId": %d,
                      "type": "TRAFFIC",
                      "description": "Traffic incident during integration test"
                    }
                    """.formatted(routeId);

            var response = mockMvc.perform(
                MockMvcRequestBuilders.post("/api/incidents")
                        .with(user("logistics@fleetops.com")
                                .roles("LOGISTICS_MANAGER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse();

            assertEquals(201, response.getStatus());
            assertNotNull(response.getContentAsString());
            JsonNode responseJson =
                objectMapper.readTree(response.getContentAsString());

            assertTrue(responseJson.hasNonNull("id"));
            assertEquals(routeId, responseJson.get("routeId").asLong());
            assertEquals("TRAFFIC", responseJson.get("type").asText());
            assertEquals("OPEN", responseJson.get("status").asText());
            assertTrue(responseJson.hasNonNull("createdAt"));
            assertTrue(responseJson.get("resolvedAt").isNull());

            incidentId = responseJson.get("id").asLong();

            // Verify that the incident really exists in PostgreSQL.
            var savedIncident = incidentRepository.findById(incidentId);

            assertTrue(savedIncident.isPresent());
            assertEquals("TRAFFIC", savedIncident.get().getType());
            assertEquals("OPEN", savedIncident.get().getStatus());

        } finally {
            if (incidentId != null) {
                incidentRepository.deleteById(incidentId);
            }

            jdbcTemplate.update(
                    "DELETE FROM routes WHERE id = ?",
                    routeId
            );
        }
    }
}
