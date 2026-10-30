
package com.fleetops.order.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.common.exception.GlobalExceptionHandler;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.order.dto.CreateOrderRequest;
import com.fleetops.order.dto.OrderResponse;
import com.fleetops.order.dto.UpdateOrderRequest;
import com.fleetops.order.service.OrderService;

class OrderControllerTest {

    private MockMvc mockMvc;
    private OrderService orderService;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        orderService = mock(OrderService.class);

        OrderController orderController = new OrderController(orderService);

        validator = new LocalValidatorFactoryBean();
        validator.setProviderClass(
                org.hibernate.validator.HibernateValidator.class);
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(orderController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {
        if (validator != null) {
            validator.close();
        }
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
                .andExpect(jsonPath("$[0].customerName")
                        .value("Carrefour Paris"))
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andExpect(jsonPath("$[0].totalWeight").value(12.50));
    }

    @Test
    void shouldGetOrderById() throws Exception {
        when(orderService.findById(10L)).thenReturn(createResponse());

        mockMvc.perform(get("/api/orders/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.customerName")
                        .value("Carrefour Paris"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldReturn404WhenOrderNotFound() throws Exception {
        when(orderService.findById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Order with id 999 not found"));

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
                .andExpect(jsonPath("$.message")
                        .value("Validation failed"));

        verify(orderService, never()).create(any(CreateOrderRequest.class));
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
    void shouldReturn400WhenUpdatingOrderWithNegativeWeight()
            throws Exception {
        mockMvc.perform(put("/api/orders/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 1,
                                  "totalWeight": -5
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Validation failed"));

        verify(orderService, never())
                .update(eq(10L), any(UpdateOrderRequest.class));
    }

    @Test
    void shouldReturn404WhenUpdatingOrderNotFound() throws Exception {
        when(orderService.update(eq(999L), any(UpdateOrderRequest.class)))
                .thenThrow(new ResourceNotFoundException(
                        "Order with id 999 not found"));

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
                                {"status": "CONFIRMED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void shouldReturn400WhenOrderStatusIsInvalid() throws Exception {
        mockMvc.perform(patch("/api/orders/10/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "INVALID"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(orderService, never()).updateStatus(anyLong(), any());
    }

    @Test
    void shouldReturn400WhenOrderStatusIsNull() throws Exception {
        mockMvc.perform(patch("/api/orders/10/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(orderService, never()).updateStatus(anyLong(), any());
    }

    @Test
    void shouldReturn400WhenOrderStatusIsMissing() throws Exception {
        mockMvc.perform(patch("/api/orders/10/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(orderService, never()).updateStatus(anyLong(), any());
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
                "Order with id 999 not found"))
                .when(orderService).deleteById(999L);

        mockMvc.perform(delete("/api/orders/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Order with id 999 not found"));
    }

    @Test
    void shouldReturn409WhenDeletingOrderLinkedToDelivery()
            throws Exception {
        doThrow(new BusinessRuleException(
                "Cannot delete order with id 10 because it is linked to a delivery"
        )).when(orderService).deleteById(10L);

        mockMvc.perform(delete("/api/orders/10"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        "Cannot delete order with id 10 because it is linked to a delivery"
                ));

        verify(orderService).deleteById(10L);
    }
}
