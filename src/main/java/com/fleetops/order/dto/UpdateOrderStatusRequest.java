package com.fleetops.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateOrderStatusRequest(

        @NotBlank(message = "Status is required")
        @Pattern(
                regexp = "PENDING|CONFIRMED|CANCELLED",
                message = "Status must be PENDING, CONFIRMED or CANCELLED"
        )
        String status

) {}