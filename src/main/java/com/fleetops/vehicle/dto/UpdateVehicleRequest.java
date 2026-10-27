package com.fleetops.vehicle.dto;

import com.fleetops.vehicle.entity.VehicleStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateVehicleRequest(

        @NotBlank(message = "Registration number is required")
        @Size(max = 50, message = "Registration number must not exceed 50 characters")
        String registrationNumber,

        @Size(max = 100, message = "Model must not exceed 100 characters")
        String model,

        @NotNull(message = "Capacity is required")
        @Positive(message = "Capacity must be greater than 0")
        BigDecimal capacityKg,

        @NotNull(message = "Status is required")
        VehicleStatus status

) {
}