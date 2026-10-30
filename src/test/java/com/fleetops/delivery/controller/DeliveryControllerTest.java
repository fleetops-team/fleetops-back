package com.fleetops.delivery.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mockito;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.common.exception.GlobalExceptionHandler;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.delivery.dto.AssignDeliveryRequest;
import com.fleetops.delivery.dto.ChangeDeliveryStatusRequest;
import com.fleetops.delivery.dto.CreateDeliveryRequest;
import com.fleetops.delivery.dto.DeliveryResponse;
import com.fleetops.delivery.dto.UpdateDeliveryRequest;
import com.fleetops.delivery.entity.DeliveryStatus;
import com.fleetops.delivery.service.DeliveryService;

class DeliveryControllerTest {

    private MockMvc mockMvc;
    private DeliveryService deliveryService;

    @BeforeEach
    void setUp() {
        deliveryService = mock(DeliveryService.class);

        DeliveryController deliveryController = new DeliveryController(deliveryService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(deliveryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private DeliveryResponse buildResponse(Long id, DeliveryStatus status) {
        return new DeliveryResponse(
                id,
                1L,
                "Carrefour Paris",
                5L,
                null,
                null,
                null,
                null,
                status,
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                null
        );
    }

    private String tomorrow() {
        return LocalDate.now().plusDays(1).toString();
    }

    @Test
    void shouldGetDeliveryById() throws Exception {
        when(deliveryService.findById(1L))
                .thenReturn(buildResponse(1L, DeliveryStatus.PENDING));

        mockMvc.perform(get("/api/deliveries/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderId").value(1))
                .andExpect(jsonPath("$.customerName").value("Carrefour Paris"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldReturn404WhenDeliveryNotFound() throws Exception {
        when(deliveryService.findById(999L))
                .thenThrow(new ResourceNotFoundException("Delivery with id 999 not found"));

        mockMvc.perform(get("/api/deliveries/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Delivery with id 999 not found"));
    }

    @Test
    void shouldGetAllDeliveries() throws Exception {
        when(deliveryService.findAll(null, null)).thenReturn(List.of(
                buildResponse(1L, DeliveryStatus.PENDING),
                buildResponse(2L, DeliveryStatus.PLANNED)
        ));

        mockMvc.perform(get("/api/deliveries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].status").value("PLANNED"));
    }

    @Test
    void shouldFilterDeliveriesByDriverAndStatus() throws Exception {
        when(deliveryService.findAll(3L, DeliveryStatus.PLANNED))
                .thenReturn(List.of(buildResponse(2L, DeliveryStatus.PLANNED)));

        mockMvc.perform(get("/api/deliveries")
                        .param("driverId", "3")
                        .param("status", "PLANNED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(2));
    }

    @Test
    void shouldCreateDelivery() throws Exception {
        when(deliveryService.create(any(CreateDeliveryRequest.class)))
                .thenReturn(buildResponse(10L, DeliveryStatus.PENDING));

        mockMvc.perform(post("/api/deliveries")
                        .contentType("application/json")
                        .content("""
                                {
                                  "orderId": 1,
                                  "plannedDate": "%s",
                                  "timeWindowStart": "09:00",
                                  "timeWindowEnd": "11:00"
                                }
                                """.formatted(tomorrow())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldReturn400WhenDeliveryDataIsInvalid() throws Exception {
        mockMvc.perform(post("/api/deliveries")
                        .contentType("application/json")
                        .content("""
                                {
                                  "plannedDate": "%s",
                                  "timeWindowStart": "09:00",
                                  "timeWindowEnd": "11:00"
                                }
                                """.formatted(tomorrow())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.orderId").value("Order id is required"));
    }

    @Test
    void shouldReturn400WhenTimeWindowEndIsBeforeStart() throws Exception {
        mockMvc.perform(post("/api/deliveries")
                        .contentType("application/json")
                        .content("""
                                {
                                  "orderId": 1,
                                  "plannedDate": "%s",
                                  "timeWindowStart": "11:00",
                                  "timeWindowEnd": "09:00"
                                }
                                """.formatted(tomorrow())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.timeWindowValid")
                        .value("Time window end must be after time window start"));
    }

    @Test
    void shouldReturn409WhenBusinessRuleIsViolatedOnCreate() throws Exception {
        when(deliveryService.create(any(CreateDeliveryRequest.class)))
                .thenThrow(new BusinessRuleException(
                        "A delivery already exists for order with id 1"));

        mockMvc.perform(post("/api/deliveries")
                        .contentType("application/json")
                        .content("""
                                {
                                  "orderId": 1,
                                  "plannedDate": "%s",
                                  "timeWindowStart": "09:00",
                                  "timeWindowEnd": "11:00"
                                }
                                """.formatted(tomorrow())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("A delivery already exists for order with id 1"));
    }

    @Test
    void shouldUpdateDeliverySchedule() throws Exception {
        when(deliveryService.updateSchedule(eq(1L), any(UpdateDeliveryRequest.class)))
                .thenReturn(buildResponse(1L, DeliveryStatus.PENDING));

        mockMvc.perform(put("/api/deliveries/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "plannedDate": "%s",
                                  "timeWindowStart": "14:00",
                                  "timeWindowEnd": "16:00"
                                }
                                """.formatted(tomorrow())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldReturn404WhenUpdatingUnknownDelivery() throws Exception {
        when(deliveryService.updateSchedule(eq(999L), any(UpdateDeliveryRequest.class)))
                .thenThrow(new ResourceNotFoundException("Delivery with id 999 not found"));

        mockMvc.perform(put("/api/deliveries/999")
                        .contentType("application/json")
                        .content("""
                                {
                                  "plannedDate": "%s",
                                  "timeWindowStart": "14:00",
                                  "timeWindowEnd": "16:00"
                                }
                                """.formatted(tomorrow())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldAssignDriverAndVehicle() throws Exception {
        when(deliveryService.assign(eq(1L), any(AssignDeliveryRequest.class)))
                .thenReturn(buildResponse(1L, DeliveryStatus.PLANNED));

        mockMvc.perform(put("/api/deliveries/1/assignment")
                        .contentType("application/json")
                        .content("""
                                {
                                  "driverId": 2,
                                  "vehicleId": 3
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLANNED"));
    }

    @Test
    void shouldReturn400WhenAssignmentIsIncomplete() throws Exception {
        mockMvc.perform(put("/api/deliveries/1/assignment")
                        .contentType("application/json")
                        .content("""
                                {
                                  "driverId": 2
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.vehicleId").value("Vehicle id is required"));
    }

    @Test
    void shouldReturn409WhenDriverIsNotAvailable() throws Exception {
        when(deliveryService.assign(eq(1L), any(AssignDeliveryRequest.class)))
                .thenThrow(new BusinessRuleException("Driver with id 2 is not available"));

        mockMvc.perform(put("/api/deliveries/1/assignment")
                        .contentType("application/json")
                        .content("""
                                {
                                  "driverId": 2,
                                  "vehicleId": 3
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Driver with id 2 is not available"));
    }

    @Test
    void shouldChangeDeliveryStatus() throws Exception {
        when(deliveryService.changeStatus(eq(1L), any(ChangeDeliveryStatusRequest.class)))
                .thenReturn(buildResponse(1L, DeliveryStatus.IN_PROGRESS));

        mockMvc.perform(patch("/api/deliveries/1/status")
                        .contentType("application/json")
                        .content("""
                                {
                                  "status": "IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void shouldReturn409WhenStatusTransitionIsInvalid() throws Exception {
        when(deliveryService.changeStatus(eq(1L), any(ChangeDeliveryStatusRequest.class)))
                .thenThrow(new BusinessRuleException(
                        "Cannot change delivery status from PENDING to DELIVERED"));

        mockMvc.perform(patch("/api/deliveries/1/status")
                        .contentType("application/json")
                        .content("""
                                {
                                  "status": "DELIVERED"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Cannot change delivery status from PENDING to DELIVERED"));
    }

    @Test
    void shouldDeleteDelivery() throws Exception {
        mockMvc.perform(delete("/api/deliveries/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn404WhenDeletingUnknownDelivery() throws Exception {
        Mockito.doThrow(new ResourceNotFoundException("Delivery with id 999 not found"))
                .when(deliveryService).deleteById(999L);

        mockMvc.perform(delete("/api/deliveries/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Delivery with id 999 not found"));
    }

    @Test
    void shouldReturn409WhenDeletingDeliveryAssignedToRoute() throws Exception {
        Mockito.doThrow(new BusinessRuleException(
            "Cannot delete delivery because it is assigned to a route"
        )).when(deliveryService).deleteById(1L);

        mockMvc.perform(delete("/api/deliveries/1"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.message").value(
                    "Cannot delete delivery because it is assigned to a route"
            ));

        Mockito.verify(deliveryService).deleteById(1L);
        }
}
