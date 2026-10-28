package com.fleetops.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:fleetops_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
@AutoConfigureMockMvc
@Transactional
class DriverVehicleIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private long createDriver(String licenseNumber) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/drivers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "firstName": "Lucas",
                                  "lastName": "Bernard",
                                  "phone": "0611111111",
                                  "licenseNumber": "%s"
                                }
                                """.formatted(licenseNumber)))
                .andExpect(status().isCreated())
                .andReturn();

        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private long createVehicle(String registrationNumber) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/vehicles")
                        .contentType("application/json")
                        .content("""
                                {
                                  "registrationNumber": "%s",
                                  "model": "Renault Master",
                                  "capacityKg": 1500.00
                                }
                                """.formatted(registrationNumber)))
                .andExpect(status().isCreated())
                .andReturn();

        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    @Test
    void shouldRunFullDriverLifecycle() throws Exception {
        long id = createDriver("INT-DRV-001");

        mockMvc.perform(get("/api/drivers/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licenseNumber").value("INT-DRV-001"))
                .andExpect(jsonPath("$.available").value(true));

        mockMvc.perform(patch("/api/drivers/" + id + "/availability")
                        .contentType("application/json")
                        .content("{\"available\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));

        mockMvc.perform(get("/api/drivers/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isEmpty());

        mockMvc.perform(delete("/api/drivers/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/drivers/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Driver with id " + id + " not found"));
    }

    @Test
    void shouldRejectDuplicateDriverLicense() throws Exception {
        createDriver("INT-DRV-002");

        mockMvc.perform(post("/api/drivers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "firstName": "Emma",
                                  "lastName": "Robert",
                                  "phone": "0622222222",
                                  "licenseNumber": "INT-DRV-002"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldRejectInvalidDriverData() throws Exception {
        mockMvc.perform(post("/api/drivers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "firstName": "",
                                  "lastName": "Robert",
                                  "licenseNumber": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void shouldRunFullVehicleLifecycle() throws Exception {
        long id = createVehicle("INT-VEH-001");

        mockMvc.perform(get("/api/vehicles/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationNumber").value("INT-VEH-001"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        mockMvc.perform(put("/api/vehicles/" + id)
                        .contentType("application/json")
                        .content("""
                                {
                                  "registrationNumber": "INT-VEH-001",
                                  "model": "Renault Trafic",
                                  "capacityKg": 1200.00,
                                  "status": "MAINTENANCE"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Renault Trafic"))
                .andExpect(jsonPath("$.status").value("MAINTENANCE"));

        mockMvc.perform(get("/api/vehicles/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isEmpty());

        mockMvc.perform(patch("/api/vehicles/" + id + "/status")
                        .contentType("application/json")
                        .content("{\"status\": \"IN_USE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_USE"));

        mockMvc.perform(delete("/api/vehicles/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/vehicles/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectDuplicateVehicleRegistration() throws Exception {
        createVehicle("INT-VEH-002");

        mockMvc.perform(post("/api/vehicles")
                        .contentType("application/json")
                        .content("""
                                {
                                  "registrationNumber": "INT-VEH-002",
                                  "model": "Ford Transit",
                                  "capacityKg": 1000.00
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}