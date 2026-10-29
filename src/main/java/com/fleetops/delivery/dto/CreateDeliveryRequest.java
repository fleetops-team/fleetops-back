package com.fleetops.delivery.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateDeliveryRequest(

        @NotNull(message = "Order id is required")
        Long orderId,

        @NotNull(message = "Planned date is required")
        @FutureOrPresent(message = "Planned date must not be in the past")
        LocalDate plannedDate,

        @NotNull(message = "Time window start is required")
        LocalTime timeWindowStart,

        @NotNull(message = "Time window end is required")
        LocalTime timeWindowEnd

) {

    @AssertTrue(message = "Time window end must be after time window start")
    public boolean isTimeWindowValid() {
        return timeWindowStart == null
                || timeWindowEnd == null
                || timeWindowEnd.isAfter(timeWindowStart);
    }
}
