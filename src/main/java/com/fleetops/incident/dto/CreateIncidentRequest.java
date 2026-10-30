
package com.fleetops.incident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateIncidentRequest(

        @NotNull(message = "Route ID is required")
        Long routeId,

        @NotBlank(message = "Incident type is required")
        @Size(max = 50, message = "Type must not exceed 50 characters")
        String type,

        @NotBlank(message = "Description is required")
        String description

) {
}
