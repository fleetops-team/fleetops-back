
package com.fleetops.incident.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fleetops.incident.dto.CreateIncidentRequest;
import com.fleetops.incident.dto.IncidentResponse;
import com.fleetops.incident.dto.UpdateIncidentRequest;
import com.fleetops.incident.service.IncidentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping
    public ResponseEntity<List<IncidentResponse>> getAllIncidents() {
        return ResponseEntity.ok(incidentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidentResponse> getIncidentById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(incidentService.findById(id));
    }

    @GetMapping("/route/{routeId}")
    public ResponseEntity<List<IncidentResponse>> getIncidentsByRoute(
            @PathVariable Long routeId
    ) {
        return ResponseEntity.ok(incidentService.findByRouteId(routeId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<IncidentResponse>> getIncidentsByStatus(
            @PathVariable String status
    ) {
        return ResponseEntity.ok(incidentService.findByStatus(status));
    }

    @PostMapping
    public ResponseEntity<IncidentResponse> createIncident(
            @Valid @RequestBody CreateIncidentRequest request
    ) {
        IncidentResponse createdIncident = incidentService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdIncident);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncidentResponse> updateIncident(
            @PathVariable Long id,
            @Valid @RequestBody UpdateIncidentRequest request
    ) {
        return ResponseEntity.ok(incidentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncident(
            @PathVariable Long id
    ) {
        incidentService.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
