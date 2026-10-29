package com.fleetops.vehicle.dto;

import com.fleetops.vehicle.entity.VehicleStatus;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateVehicleRequest(

        @NotBlank(message = "Registration number is required")
        @Pattern(
                regexp = "^[A-Z]{2}-\\d{3}-[A-Z]{2}$",
                message = "Registration number must follow the format AB-123-CD"
        )
        String registrationNumber,

        @Size(max = 100, message = "Model must not exceed 100 characters")
        String model,

        @NotNull(message = "Capacity is required")
        @Positive(message = "Capacity must be greater than 0")
        @Digits(integer = 8, fraction = 2, message = "Capacity must have at most 8 digits and 2 decimals")
        BigDecimal capacityKg,

        @NotNull(message = "Status is required")
        VehicleStatus status

) {
}