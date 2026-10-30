
package com.fleetops.incident.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.incident.dto.CreateIncidentRequest;
import com.fleetops.incident.dto.IncidentResponse;
import com.fleetops.incident.dto.UpdateIncidentRequest;
import com.fleetops.incident.entity.Incident;
import com.fleetops.incident.repository.IncidentRepository;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final JdbcTemplate jdbcTemplate;

    public IncidentService(
            IncidentRepository incidentRepository,
            JdbcTemplate jdbcTemplate
    ) {
        this.incidentRepository = incidentRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<IncidentResponse> findAll() {
        return incidentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public IncidentResponse findById(Long id) {
        Incident incident = getIncident(id);
        return toResponse(incident);
    }

    public List<IncidentResponse> findByRouteId(Long routeId) {
        return incidentRepository.findByRouteId(routeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<IncidentResponse> findByStatus(String status) {
        return incidentRepository.findByStatus(status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public IncidentResponse create(CreateIncidentRequest request) {
        validateRouteExists(request.routeId());

        Incident incident = new Incident(
                request.routeId(),
                request.type(),
                request.description()
        );

        Incident savedIncident = incidentRepository.save(incident);

        return toResponse(savedIncident);
    }

    public IncidentResponse update(
            Long id,
            UpdateIncidentRequest request
    ) {
        Incident incident = getIncident(id);

        if ("RESOLVED".equals(incident.getStatus())
                && !"RESOLVED".equals(request.status())) {
            throw new BusinessRuleException(
                    "A resolved incident cannot be reopened"
            );
        }

        incident.setType(request.type());
        incident.setDescription(request.description());

        if ("RESOLVED".equals(request.status())
                && !"RESOLVED".equals(incident.getStatus())) {
            incident.setResolvedAt(LocalDateTime.now());
        }

        incident.setStatus(request.status());

        Incident updatedIncident = incidentRepository.save(incident);

        return toResponse(updatedIncident);
    }

    public void deleteById(Long id) {
        if (!incidentRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Incident with id " + id + " not found"
            );
        }

        incidentRepository.deleteById(id);
    }

    private Incident getIncident(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Incident with id " + id + " not found"
                ));
    }

    private void validateRouteExists(Long routeId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM routes WHERE id = ?",
                Integer.class,
                routeId
        );

        if (count == null || count == 0) {
            throw new ResourceNotFoundException(
                    "Route with id " + routeId + " not found"
            );
        }
    }

    private IncidentResponse toResponse(Incident incident) {
        return new IncidentResponse(
                incident.getId(),
                incident.getRouteId(),
                incident.getType(),
                incident.getDescription(),
                incident.getStatus(),
                incident.getCreatedAt(),
                incident.getResolvedAt()
        );
    }
}
