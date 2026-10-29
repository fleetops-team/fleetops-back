package com.fleetops.vehicle.dto;

import com.fleetops.vehicle.entity.VehicleStatus;

import java.math.BigDecimal;

public record VehicleResponse(
        Long id,
        String registrationNumber,
        String model,
        BigDecimal capacityKg,
        VehicleStatus status
) {
}