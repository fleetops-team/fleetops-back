
package com.fleetops.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
    Long id,
    Long customerId,
    String customerName,
    String status,
    LocalDateTime orderDate,
    BigDecimal totalWeight
) {}
