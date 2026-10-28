package com.fleetops.driver.controller;

import com.fleetops.common.exception.DuplicateResourceException;
import com.fleetops.common.exception.GlobalExceptionHandler;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.driver.dto.CreateDriverRequest;
import com.fleetops.driver.dto.DriverResponse;
import com.fleetops.driver.dto.UpdateDriverRequest;
import com.fleetops.driver.service.DriverService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DriverControllerTest {

    private MockMvc mockMvc;
    private DriverService driverService;

    @BeforeEach
    void setUp() {
        driverService = mock(DriverService.class);

        DriverController driverController = new DriverController(driverService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(driverController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldGetAllDrivers() throws Exception {
        when(driverService.findAll()).thenReturn(List.of(
                new DriverResponse(1L, "Lucas", "Bernard", "0611111111", "DRV-001", true),
                new DriverResponse(2L, "Emma", "Robert", "0622222222", "DRV-002", false)
        ));

        mockMvc.perform(get("/api/drivers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("Lucas"))
                .andExpect(jsonPath("$[1].licenseNumber").value("DRV-002"));
    }

    @Test
    void shouldGetAvailableDrivers() throws Exception {
        when(driverService.findAvailable()).thenReturn(List.of(
                new DriverResponse(1L, "Lucas", "Bernard", "0611111111", "DRV-001", true)
        ));

        mockMvc.perform(get("/api/drivers/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].available").value(true));
    }

    @Test
    void shouldGetDriverById() throws Exception {
        when(driverService.findById(1L)).thenReturn(
                new DriverResponse(1L, "Lucas", "Bernard", "0611111111", "DRV-001", true)
        );

        mockMvc.perform(get("/api/drivers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Lucas"))
                .andExpect(jsonPath("$.lastName").value("Bernard"))
                .andExpect(jsonPath("$.phone").value("0611111111"))
                .andExpect(jsonPath("$.licenseNumber").value("DRV-001"))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void shouldReturn404WhenDriverNotFound() throws Exception {
        when(driverService.findById(999L))
                .thenThrow(new ResourceNotFoundException("Driver with id 999 not found"));

        mockMvc.perform(get("/api/drivers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Driver with id 999 not found"));
    }

    @Test
    void shouldCreateDriver() throws Exception {
        when(driverService.create(any(CreateDriverRequest.class))).thenReturn(
                new DriverResponse(5L, "Hugo", "Petit", "0633333333", "DRV-003", true)
        );

        mockMvc.perform(post("/api/drivers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "firstName": "Hugo",
                                  "lastName": "Petit",
                                  "phone": "0633333333",
                                  "licenseNumber": "DRV-003"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.firstName").value("Hugo"))
                .andExpect(jsonPath("$.licenseNumber").value("DRV-003"))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void shouldReturn400WhenDriverDataIsInvalid() throws Exception {
        mockMvc.perform(post("/api/drivers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "firstName": "",
                                  "lastName": "Petit",
                                  "phone": "0633333333",
                                  "licenseNumber": "abc"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.firstName").value("First name is required"))
                .andExpect(jsonPath("$.errors.licenseNumber").value("License number must follow the format DRV-123"));
    }

    @Test
    void shouldReturn409WhenLicenseNumberAlreadyExists() throws Exception {
        when(driverService.create(any(CreateDriverRequest.class)))
                .thenThrow(new DuplicateResourceException(
                        "Driver with license number DRV-001 already exists"
                ));

        mockMvc.perform(post("/api/drivers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "firstName": "Hugo",
                                  "lastName": "Petit",
                                  "phone": "0633333333",
                                  "licenseNumber": "DRV-001"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Driver with license number DRV-001 already exists"));
    }

    @Test
    void shouldUpdateDriver() throws Exception {
        when(driverService.update(eq(1L), any(UpdateDriverRequest.class))).thenReturn(
                new DriverResponse(1L, "Lucas", "Martin", "0699999999", "DRV-009", false)
        );

        mockMvc.perform(put("/api/drivers/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "firstName": "Lucas",
                                  "lastName": "Martin",
                                  "phone": "0699999999",
                                  "licenseNumber": "DRV-009",
                                  "available": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.lastName").value("Martin"))
                .andExpect(jsonPath("$.licenseNumber").value("DRV-009"))
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    void shouldReturn404WhenUpdatingDriverNotFound() throws Exception {
        when(driverService.update(eq(999L), any(UpdateDriverRequest.class)))
                .thenThrow(new ResourceNotFoundException("Driver with id 999 not found"));

        mockMvc.perform(put("/api/drivers/999")
                        .contentType("application/json")
                        .content("""
                                {
                                  "firstName": "Unknown",
                                  "lastName": "Driver",
                                  "phone": "0612345678",
                                  "licenseNumber": "DRV-999",
                                  "available": true
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Driver with id 999 not found"));
    }

    @Test
    void shouldUpdateDriverAvailability() throws Exception {
        when(driverService.updateAvailability(1L, false)).thenReturn(
                new DriverResponse(1L, "Lucas", "Bernard", "0611111111", "DRV-001", false)
        );

        mockMvc.perform(patch("/api/drivers/1/availability")
                        .contentType("application/json")
                        .content("""
                                {
                                  "available": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    void shouldReturn400WhenAvailabilityIsMissing() throws Exception {
        mockMvc.perform(patch("/api/drivers/1/availability")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.available").value("Availability is required"));
    }

    @Test
    void shouldDeleteDriver() throws Exception {
        mockMvc.perform(delete("/api/drivers/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn404WhenDeletingDriverNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Driver with id 999 not found"))
                .when(driverService).deleteById(999L);

        mockMvc.perform(delete("/api/drivers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Driver with id 999 not found"));
    }

    @Test
    void shouldReturn400WhenPhoneFormatIsInvalid() throws Exception {
        mockMvc.perform(post("/api/drivers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "firstName": "Hugo",
                                  "lastName": "Petit",
                                  "phone": "12345",
                                  "licenseNumber": "DRV-003"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.phone")
                        .value("Phone must be a valid French number, e.g. 0612345678"));
    }}
