package com.fleetops.vehicle.controller;

import com.fleetops.common.exception.DuplicateResourceException;
import com.fleetops.common.exception.GlobalExceptionHandler;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.vehicle.dto.CreateVehicleRequest;
import com.fleetops.vehicle.dto.UpdateVehicleRequest;
import com.fleetops.vehicle.dto.VehicleResponse;
import com.fleetops.vehicle.entity.VehicleStatus;
import com.fleetops.vehicle.service.VehicleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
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

class VehicleControllerTest {

    private MockMvc mockMvc;
    private VehicleService vehicleService;

    @BeforeEach
    void setUp() {
        vehicleService = mock(VehicleService.class);

        VehicleController vehicleController = new VehicleController(vehicleService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(vehicleController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldGetAllVehicles() throws Exception {
        when(vehicleService.findAll()).thenReturn(List.of(
                new VehicleResponse(1L, "AB-123-CD", "Renault Master",
                        new BigDecimal("1500.00"), VehicleStatus.AVAILABLE),
                new VehicleResponse(2L, "IJ-789-KL", "Ford Transit",
                        new BigDecimal("1000.00"), VehicleStatus.MAINTENANCE)
        ));

        mockMvc.perform(get("/api/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].registrationNumber").value("AB-123-CD"))
                .andExpect(jsonPath("$[1].status").value("MAINTENANCE"));
    }

    @Test
    void shouldGetAvailableVehicles() throws Exception {
        when(vehicleService.findAvailable()).thenReturn(List.of(
                new VehicleResponse(1L, "AB-123-CD", "Renault Master",
                        new BigDecimal("1500.00"), VehicleStatus.AVAILABLE)
        ));

        mockMvc.perform(get("/api/vehicles/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));
    }

    @Test
    void shouldGetVehicleById() throws Exception {
        when(vehicleService.findById(1L)).thenReturn(
                new VehicleResponse(1L, "AB-123-CD", "Renault Master",
                        new BigDecimal("1500.00"), VehicleStatus.AVAILABLE)
        );

        mockMvc.perform(get("/api/vehicles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.registrationNumber").value("AB-123-CD"))
                .andExpect(jsonPath("$.model").value("Renault Master"))
                .andExpect(jsonPath("$.capacityKg").value(1500.0))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void shouldReturn404WhenVehicleNotFound() throws Exception {
        when(vehicleService.findById(999L))
                .thenThrow(new ResourceNotFoundException("Vehicle with id 999 not found"));

        mockMvc.perform(get("/api/vehicles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Vehicle with id 999 not found"));
    }

    @Test
    void shouldCreateVehicle() throws Exception {
        when(vehicleService.create(any(CreateVehicleRequest.class))).thenReturn(
                new VehicleResponse(7L, "MN-012-OP", "Peugeot Boxer",
                        new BigDecimal("900.00"), VehicleStatus.AVAILABLE)
        );

        mockMvc.perform(post("/api/vehicles")
                        .contentType("application/json")
                        .content("""
                                {
                                  "registrationNumber": "MN-012-OP",
                                  "model": "Peugeot Boxer",
                                  "capacityKg": 900.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.registrationNumber").value("MN-012-OP"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void shouldReturn400WhenVehicleDataIsInvalid() throws Exception {
        mockMvc.perform(post("/api/vehicles")
                        .contentType("application/json")
                        .content("""
                                {
                                  "registrationNumber": "bad",
                                  "model": "Peugeot Boxer",
                                  "capacityKg": -5
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.registrationNumber")
                        .value("Registration number must follow the format AB-123-CD"))
                .andExpect(jsonPath("$.errors.capacityKg")
                        .value("Capacity must be greater than 0"));
    }

    @Test
    void shouldReturn409WhenRegistrationNumberAlreadyExists() throws Exception {
        when(vehicleService.create(any(CreateVehicleRequest.class)))
                .thenThrow(new DuplicateResourceException(
                        "Vehicle with registration number AB-123-CD already exists"
                ));

        mockMvc.perform(post("/api/vehicles")
                        .contentType("application/json")
                        .content("""
                                {
                                  "registrationNumber": "AB-123-CD",
                                  "model": "Peugeot Boxer",
                                  "capacityKg": 900.00
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Vehicle with registration number AB-123-CD already exists"));
    }

    @Test
    void shouldUpdateVehicle() throws Exception {
        when(vehicleService.update(eq(1L), any(UpdateVehicleRequest.class))).thenReturn(
                new VehicleResponse(1L, "AB-999-ZZ", "Renault Trafic",
                        new BigDecimal("1200.00"), VehicleStatus.MAINTENANCE)
        );

        mockMvc.perform(put("/api/vehicles/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "registrationNumber": "AB-999-ZZ",
                                  "model": "Renault Trafic",
                                  "capacityKg": 1200.00,
                                  "status": "MAINTENANCE"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.registrationNumber").value("AB-999-ZZ"))
                .andExpect(jsonPath("$.status").value("MAINTENANCE"));
    }

    @Test
    void shouldReturn404WhenUpdatingVehicleNotFound() throws Exception {
        when(vehicleService.update(eq(999L), any(UpdateVehicleRequest.class)))
                .thenThrow(new ResourceNotFoundException("Vehicle with id 999 not found"));

        mockMvc.perform(put("/api/vehicles/999")
                        .contentType("application/json")
                        .content("""
                                {
                                  "registrationNumber": "XX-000-XX",
                                  "model": "Unknown",
                                  "capacityKg": 500.00,
                                  "status": "AVAILABLE"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Vehicle with id 999 not found"));
    }

    @Test
    void shouldUpdateVehicleStatus() throws Exception {
        when(vehicleService.updateStatus(1L, VehicleStatus.IN_USE)).thenReturn(
                new VehicleResponse(1L, "AB-123-CD", "Renault Master",
                        new BigDecimal("1500.00"), VehicleStatus.IN_USE)
        );

        mockMvc.perform(patch("/api/vehicles/1/status")
                        .contentType("application/json")
                        .content("""
                                {
                                  "status": "IN_USE"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_USE"));
    }

    @Test
    void shouldReturn400WhenStatusIsMissing() throws Exception {
        mockMvc.perform(patch("/api/vehicles/1/status")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").value("Status is required"));
    }

    @Test
    void shouldDeleteVehicle() throws Exception {
        mockMvc.perform(delete("/api/vehicles/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn404WhenDeletingVehicleNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Vehicle with id 999 not found"))
                .when(vehicleService).deleteById(999L);

        mockMvc.perform(delete("/api/vehicles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Vehicle with id 999 not found"));
    }

    @Test
    void shouldReturn400WhenCapacityHasTooManyDigits() throws Exception {
        mockMvc.perform(post("/api/vehicles")
                        .contentType("application/json")
                        .content("""
                                {
                                  "registrationNumber": "MN-012-OP",
                                  "model": "Peugeot Boxer",
                                  "capacityKg": 123456789.00
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.capacityKg")
                        .value("Capacity must have at most 8 digits and 2 decimals"));
    }}
