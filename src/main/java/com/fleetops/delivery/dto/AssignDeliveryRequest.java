package com.fleetops.delivery.dto;

import jakarta.validation.constraints.NotNull;

public record AssignDeliveryRequest(

        @NotNull(message = "Driver id is required")
        Long driverId,

        @NotNull(message = "Vehicle id is required")
        Long vehicleId

) {
}
