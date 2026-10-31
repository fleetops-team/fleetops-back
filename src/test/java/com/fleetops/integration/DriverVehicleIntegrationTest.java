package com.fleetops.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:fleetops_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
@AutoConfigureMockMvc
@Transactional
@WithMockUser(
    username = "logistics@fleetops.com",
    roles = {"LOGISTICS_MANAGER"}
)
class DriverVehicleIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    private long createDriver(String licenseNumber) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/drivers")
                        .with(csrf())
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
                        .with(csrf())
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
        long id = createDriver("DRV-901");

        mockMvc.perform(get("/api/drivers/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licenseNumber").value("DRV-901"))
                .andExpect(jsonPath("$.available").value(true));

        mockMvc.perform(patch("/api/drivers/" + id + "/availability")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"available\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));

        mockMvc.perform(get("/api/drivers/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isEmpty());

        mockMvc.perform(delete("/api/drivers/" + id)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/drivers/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Driver with id " + id + " not found"));
    }

    @Test
    void shouldRejectDuplicateDriverLicense() throws Exception {
        createDriver("DRV-902");

        mockMvc.perform(post("/api/drivers")
                        .with(csrf())
                        .contentType("application/json")
                        .content("""
                                {
                                  "firstName": "Emma",
                                  "lastName": "Robert",
                                  "phone": "0622222222",
                                  "licenseNumber": "DRV-902"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldRejectInvalidDriverData() throws Exception {
        mockMvc.perform(post("/api/drivers")
                        .with(csrf())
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
        long id = createVehicle("IT-001-AA");

        mockMvc.perform(get("/api/vehicles/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationNumber").value("IT-001-AA"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        mockMvc.perform(put("/api/vehicles/" + id)
                        .with(csrf())
                        .contentType("application/json")
                        .content("""
                                {
                                  "registrationNumber": "IT-001-AA",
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
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"status\": \"IN_USE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_USE"));

        mockMvc.perform(delete("/api/vehicles/" + id)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/vehicles/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectDuplicateVehicleRegistration() throws Exception {
        createVehicle("IT-002-AA");

        mockMvc.perform(post("/api/vehicles")
                        .with(csrf())
                        .contentType("application/json")
                        .content("""
                                {
                                  "registrationNumber": "IT-002-AA",
                                  "model": "Ford Transit",
                                  "capacityKg": 1000.00
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}