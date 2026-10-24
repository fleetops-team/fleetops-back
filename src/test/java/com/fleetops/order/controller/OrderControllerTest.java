
package com.fleetops.order.controller;

import com.fleetops.common.exception.GlobalExceptionHandler;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.order.dto.CreateOrderRequest;
import com.fleetops.order.dto.OrderResponse;
import com.fleetops.order.dto.UpdateOrderRequest;
import com.fleetops.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderControllerTest {

    private MockMvc mockMvc;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = mock(OrderService.class);

        OrderController orderController = new OrderController(orderService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(orderController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private OrderResponse createResponse() {
        return new OrderResponse(
                10L,
                1L,
                "Carrefour Paris",
                "PENDING",
                LocalDateTime.of(2026, 10, 24, 10, 0),
                new BigDecimal("12.50")
        );
    }

    @Test
    void shouldGetAllOrders() throws Exception {
        when(orderService.findAll()).thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].customerId").value(1))
                .andExpect(jsonPath("$[0].customerName").value("Carrefour Paris"))
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andExpect(jsonPath("$[0].totalWeight").value(12.50));
    }

    @Test
    void shouldGetOrderById() throws Exception {
        when(orderService.findById(10L)).thenReturn(createResponse());

        mockMvc.perform(get("/api/orders/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.customerName").value("Carrefour Paris"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldReturn404WhenOrderNotFound() throws Exception {
        when(orderService.findById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Order with id 999 not found"
                ));

        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Order with id 999 not found"));
    }

    @Test
    void shouldCreateOrder() throws Exception {
        when(orderService.create(any(CreateOrderRequest.class)))
                .thenReturn(createResponse());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 1,
                                  "totalWeight": 12.50
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalWeight").value(12.50));
    }

    @Test
    void shouldReturn400WhenOrderDataIsInvalid() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": null,
                                  "totalWeight": -5
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void shouldUpdateOrder() throws Exception {
        OrderResponse response = new OrderResponse(
                10L,
                1L,
                "Carrefour Paris",
                "PENDING",
                LocalDateTime.of(2026, 10, 24, 10, 0),
                new BigDecimal("30.00")
        );

        when(orderService.update(eq(10L), any(UpdateOrderRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/orders/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 1,
                                  "totalWeight": 30.00
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.totalWeight").value(30.00));
    }

    @Test
    void shouldReturn404WhenUpdatingOrderNotFound() throws Exception {
        when(orderService.update(eq(999L), any(UpdateOrderRequest.class)))
                .thenThrow(new ResourceNotFoundException(
                        "Order with id 999 not found"
                ));

        mockMvc.perform(put("/api/orders/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 1,
                                  "totalWeight": 30.00
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldUpdateOrderStatus() throws Exception {
        OrderResponse response = new OrderResponse(
                10L,
                1L,
                "Carrefour Paris",
                "CONFIRMED",
                LocalDateTime.of(2026, 10, 24, 10, 0),
                new BigDecimal("12.50")
        );

        when(orderService.updateStatus(10L, "CONFIRMED"))
                .thenReturn(response);

        mockMvc.perform(patch("/api/orders/10/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "CONFIRMED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void shouldReturn400WhenOrderStatusIsInvalid() throws Exception {
        when(orderService.updateStatus(10L, "INVALID"))
                .thenThrow(new IllegalArgumentException(
                        "Status must be PENDING, CONFIRMED or CANCELLED"
                ));

        mockMvc.perform(patch("/api/orders/10/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "INVALID"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldDeleteOrder() throws Exception {
        mockMvc.perform(delete("/api/orders/10"))
                .andExpect(status().isNoContent());

        verify(orderService).deleteById(10L);
    }

    @Test
    void shouldReturn404WhenDeletingOrderNotFound() throws Exception {
        doThrow(new ResourceNotFoundException(
                "Order with id 999 not found"
        )).when(orderService).deleteById(999L);

        mockMvc.perform(delete("/api/orders/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Order with id 999 not found"));
    }
}
