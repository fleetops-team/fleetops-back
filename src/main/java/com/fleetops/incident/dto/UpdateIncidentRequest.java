
package com.fleetops.incident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateIncidentRequest(

        @NotBlank(message = "Incident type is required")
        @Size(max = 50, message = "Type must not exceed 50 characters")
        String type,

        @NotBlank(message = "Description is required")
        String description,

        @NotNull(message = "Status is required")
        @Pattern(
                regexp = "OPEN|IN_PROGRESS|RESOLVED",
                message = "Status must be OPEN, IN_PROGRESS or RESOLVED"
        )
        String status

) {
}
