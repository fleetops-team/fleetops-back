
package com.fleetops.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateOrderRequest(
    @NotNull(message = "Customer ID is required")
    Long customerId,

    @NotNull(message = "Total weight is required")
    @PositiveOrZero(message = "Total weight must be zero or positive")
    BigDecimal totalWeight
) {}
