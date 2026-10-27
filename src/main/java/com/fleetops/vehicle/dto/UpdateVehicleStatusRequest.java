package com.fleetops.vehicle.dto;

import com.fleetops.vehicle.entity.VehicleStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateVehicleStatusRequest(

        @NotNull(message = "Status is required")
        VehicleStatus status

) {
}