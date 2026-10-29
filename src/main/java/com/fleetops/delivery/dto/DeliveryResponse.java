package com.fleetops.delivery.dto;

import com.fleetops.delivery.entity.DeliveryStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record DeliveryResponse(
        Long id,
        Long orderId,
        String customerName,
        Long deliveryAddressId,
        Long driverId,
        String driverName,
        Long vehicleId,
        String vehicleRegistrationNumber,
        DeliveryStatus status,
        LocalDate plannedDate,
        LocalTime timeWindowStart,
        LocalTime timeWindowEnd,
        LocalDateTime deliveredAt
) {
}
