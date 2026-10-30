
package com.fleetops.incident.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.common.exception.GlobalExceptionHandler;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.incident.dto.CreateIncidentRequest;
import com.fleetops.incident.dto.IncidentResponse;
import com.fleetops.incident.dto.UpdateIncidentRequest;
import com.fleetops.incident.service.IncidentService;

class IncidentControllerTest {

    private MockMvc mockMvc;
    private IncidentService incidentService;

    @BeforeEach
    void setUp() {
        incidentService = mock(IncidentService.class);

        IncidentController controller =
                new IncidentController(incidentService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private IncidentResponse incidentResponse() {
        return new IncidentResponse(
                1L,
                1L,
                "TRAFFIC",
                "Heavy traffic detected",
                "OPEN",
                LocalDateTime.of(2026, 10, 30, 10, 0),
                null
        );
    }

    @Test
    void shouldGetAllIncidents() throws Exception {
        when(incidentService.findAll())
                .thenReturn(List.of(incidentResponse()));

        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].type").value("TRAFFIC"))
                .andExpect(jsonPath("$[0].status").value("OPEN"));
    }

    @Test
    void shouldGetIncidentById() throws Exception {
        when(incidentService.findById(1L))
                .thenReturn(incidentResponse());

        mockMvc.perform(get("/api/incidents/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.routeId").value(1))
                .andExpect(jsonPath("$.type").value("TRAFFIC"));
    }

    @Test
    void shouldReturn404WhenIncidentNotFound() throws Exception {
        when(incidentService.findById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Incident with id 999 not found"
                ));

        mockMvc.perform(get("/api/incidents/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Incident with id 999 not found"));
    }

    @Test
    void shouldGetIncidentsByRoute() throws Exception {
        when(incidentService.findByRouteId(1L))
                .thenReturn(List.of(incidentResponse()));

        mockMvc.perform(get("/api/incidents/route/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].routeId").value(1));
    }

    @Test
    void shouldGetIncidentsByStatus() throws Exception {
        when(incidentService.findByStatus("OPEN"))
                .thenReturn(List.of(incidentResponse()));

        mockMvc.perform(get("/api/incidents/status/OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("OPEN"));
    }

    @Test
    void shouldCreateIncident() throws Exception {
        when(incidentService.create(any(CreateIncidentRequest.class)))
                .thenReturn(incidentResponse());

        mockMvc.perform(post("/api/incidents")
                        .contentType("application/json")
                        .content("""
                            {
                              "routeId": 1,
                              "type": "TRAFFIC",
                              "description": "Heavy traffic detected"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void shouldReturn400WhenCreatingInvalidIncident() throws Exception {
        mockMvc.perform(post("/api/incidents")
                        .contentType("application/json")
                        .content("""
                            {
                              "routeId": 1,
                              "type": "",
                              "description": ""
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.type")
                        .value("Incident type is required"))
                .andExpect(jsonPath("$.errors.description")
                        .value("Description is required"));

        verify(incidentService, never())
                .create(any(CreateIncidentRequest.class));
    }

    @Test
    void shouldReturn404WhenRouteDoesNotExist() throws Exception {
        when(incidentService.create(any(CreateIncidentRequest.class)))
                .thenThrow(new ResourceNotFoundException(
                        "Route with id 999 not found"
                ));

        mockMvc.perform(post("/api/incidents")
                        .contentType("application/json")
                        .content("""
                            {
                              "routeId": 999,
                              "type": "TRAFFIC",
                              "description": "Unknown route"
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Route with id 999 not found"));
    }

    @Test
    void shouldUpdateIncident() throws Exception {
        IncidentResponse updated = new IncidentResponse(
                1L,
                1L,
                "TRAFFIC",
                "Traffic being managed",
                "IN_PROGRESS",
                LocalDateTime.of(2026, 10, 30, 10, 0),
                null
        );

        when(incidentService.update(
                eq(1L),
                any(UpdateIncidentRequest.class)
        )).thenReturn(updated);

        mockMvc.perform(put("/api/incidents/1")
                        .contentType("application/json")
                        .content("""
                            {
                              "type": "TRAFFIC",
                              "description": "Traffic being managed",
                              "status": "IN_PROGRESS"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.description")
                        .value("Traffic being managed"));
    }

    @Test
    void shouldReturn400WhenStatusIsInvalid() throws Exception {
        mockMvc.perform(put("/api/incidents/1")
                        .contentType("application/json")
                        .content("""
                            {
                              "type": "TRAFFIC",
                              "description": "Test incident",
                              "status": "UNKNOWN"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status")
                        .value("Status must be OPEN, IN_PROGRESS or RESOLVED"));

        verify(incidentService, never())
                .update(eq(1L), any(UpdateIncidentRequest.class));
    }

    @Test
    void shouldReturn409WhenReopeningResolvedIncident() throws Exception {
        when(incidentService.update(
                eq(1L),
                any(UpdateIncidentRequest.class)
        )).thenThrow(new BusinessRuleException(
                "A resolved incident cannot be reopened"
        ));

        mockMvc.perform(put("/api/incidents/1")
                        .contentType("application/json")
                        .content("""
                            {
                              "type": "TRAFFIC",
                              "description": "Attempt to reopen",
                              "status": "OPEN"
                            }
                            """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("A resolved incident cannot be reopened"));
    }

    @Test
    void shouldDeleteIncident() throws Exception {
        mockMvc.perform(delete("/api/incidents/1"))
                .andExpect(status().isNoContent());

        verify(incidentService).deleteById(1L);
    }

    @Test
    void shouldReturn404WhenDeletingUnknownIncident() throws Exception {
        doThrow(new ResourceNotFoundException(
                "Incident with id 999 not found"
        )).when(incidentService).deleteById(999L);

        mockMvc.perform(delete("/api/incidents/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
