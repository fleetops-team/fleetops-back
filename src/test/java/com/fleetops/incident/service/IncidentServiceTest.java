
package com.fleetops.incident.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.incident.dto.CreateIncidentRequest;
import com.fleetops.incident.dto.IncidentResponse;
import com.fleetops.incident.dto.UpdateIncidentRequest;
import com.fleetops.incident.entity.Incident;
import com.fleetops.incident.repository.IncidentRepository;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private JdbcTemplate jdbcTemplate;

    private IncidentService incidentService;

    @BeforeEach
    void setUp() {
        incidentService = new IncidentService(
                incidentRepository,
                jdbcTemplate
        );
    }

    private Incident createIncident() {
        Incident incident = new Incident(
                1L,
                "TRAFFIC",
                "Heavy traffic detected"
        );
        incident.setId(1L);
        return incident;
    }

    @Test
    void shouldFindAllIncidents() {
        when(incidentRepository.findAll())
                .thenReturn(List.of(createIncident()));

        List<IncidentResponse> responses = incidentService.findAll();

        assertEquals(1, responses.size());
        assertEquals("TRAFFIC", responses.get(0).type());
    }

    @Test
    void shouldFindIncidentById() {
        when(incidentRepository.findById(1L))
                .thenReturn(Optional.of(createIncident()));

        IncidentResponse response = incidentService.findById(1L);

        assertEquals(1L, response.id());
        assertEquals("OPEN", response.status());
    }

    @Test
    void shouldThrowExceptionWhenIncidentNotFound() {
        when(incidentRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> incidentService.findById(999L)
        );

        assertEquals(
                "Incident with id 999 not found",
                exception.getMessage()
        );
    }

    @Test
    void shouldFindIncidentsByRouteId() {
        when(incidentRepository.findByRouteId(1L))
                .thenReturn(List.of(createIncident()));

        List<IncidentResponse> responses =
                incidentService.findByRouteId(1L);

        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).routeId());
    }

    @Test
    void shouldFindIncidentsByStatus() {
        when(incidentRepository.findByStatus("OPEN"))
                .thenReturn(List.of(createIncident()));

        List<IncidentResponse> responses =
                incidentService.findByStatus("OPEN");

        assertEquals(1, responses.size());
        assertEquals("OPEN", responses.get(0).status());
    }

    @Test
    void shouldCreateIncident() {
        CreateIncidentRequest request = new CreateIncidentRequest(
                1L,
                "TRAFFIC",
                "Heavy traffic detected"
        );

        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Integer.class),
                eq(1L)
        )).thenReturn(1);

        when(incidentRepository.save(any(Incident.class)))
                .thenAnswer(invocation -> {
                    Incident incident = invocation.getArgument(0);
                    incident.setId(2L);
                    return incident;
                });

        IncidentResponse response = incidentService.create(request);

        assertEquals(2L, response.id());
        assertEquals("OPEN", response.status());
        assertEquals(1L, response.routeId());
    }

    @Test
    void shouldRejectIncidentWhenRouteDoesNotExist() {
        CreateIncidentRequest request = new CreateIncidentRequest(
                999L,
                "TRAFFIC",
                "Unknown route"
        );

        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Integer.class),
                eq(999L)
        )).thenReturn(0);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> incidentService.create(request)
        );

        assertEquals(
                "Route with id 999 not found",
                exception.getMessage()
        );

        verify(incidentRepository, never()).save(any(Incident.class));
    }

    @Test
    void shouldUpdateIncident() {
        Incident incident = createIncident();

        UpdateIncidentRequest request = new UpdateIncidentRequest(
                "TRAFFIC",
                "Traffic is being managed",
                "IN_PROGRESS"
        );

        when(incidentRepository.findById(1L))
                .thenReturn(Optional.of(incident));

        when(incidentRepository.save(any(Incident.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        IncidentResponse response = incidentService.update(1L, request);

        assertEquals("IN_PROGRESS", response.status());
        assertEquals("Traffic is being managed", response.description());
        assertNull(response.resolvedAt());
    }

    @Test
    void shouldSetResolvedAtWhenIncidentIsResolved() {
        Incident incident = createIncident();

        UpdateIncidentRequest request = new UpdateIncidentRequest(
                "TRAFFIC",
                "Traffic cleared",
                "RESOLVED"
        );

        when(incidentRepository.findById(1L))
                .thenReturn(Optional.of(incident));

        when(incidentRepository.save(any(Incident.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        IncidentResponse response = incidentService.update(1L, request);

        assertEquals("RESOLVED", response.status());
        assertNotNull(response.resolvedAt());
    }

    @Test
    void shouldRejectReopeningResolvedIncident() {
        Incident incident = createIncident();
        incident.setStatus("RESOLVED");

        UpdateIncidentRequest request = new UpdateIncidentRequest(
                "TRAFFIC",
                "Attempt to reopen",
                "OPEN"
        );

        when(incidentRepository.findById(1L))
                .thenReturn(Optional.of(incident));

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> incidentService.update(1L, request)
        );

        assertEquals(
                "A resolved incident cannot be reopened",
                exception.getMessage()
        );

        verify(incidentRepository, never()).save(any(Incident.class));
    }

    @Test
    void shouldDeleteIncident() {
        when(incidentRepository.existsById(1L))
                .thenReturn(true);

        incidentService.deleteById(1L);

        verify(incidentRepository).deleteById(1L);
    }

    @Test
    void shouldRejectDeletingUnknownIncident() {
        when(incidentRepository.existsById(999L))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> incidentService.deleteById(999L)
        );

        verify(incidentRepository, never()).deleteById(anyLong());
    }
}
