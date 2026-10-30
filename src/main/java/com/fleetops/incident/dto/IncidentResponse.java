
package com.fleetops.incident.dto;

import java.time.LocalDateTime;

public record IncidentResponse(
        Long id,
        Long routeId,
        String type,
        String description,
        String status,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt
) {
}

