package com.fleetops.delivery.dto;

import com.fleetops.delivery.entity.DeliveryStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeDeliveryStatusRequest(

        @NotNull(message = "Status is required")
        DeliveryStatus status

) {
}
