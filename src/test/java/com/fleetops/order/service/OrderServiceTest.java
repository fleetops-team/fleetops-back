
package com.fleetops.order.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.customer.entity.Customer;
import com.fleetops.customer.repository.CustomerRepository;
import com.fleetops.order.dto.CreateOrderRequest;
import com.fleetops.order.dto.OrderResponse;
import com.fleetops.order.dto.UpdateOrderRequest;
import com.fleetops.order.entity.Order;
import com.fleetops.order.repository.OrderRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, customerRepository);
    }

    private Customer createCustomer() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Carrefour Paris");
        customer.setEmail("contact@carrefour.fr");
        customer.setPhone("0145000001");
        return customer;
    }

    private Order createOrder(Customer customer) {
        Order order = new Order();
        order.setId(10L);
        order.setCustomer(customer);
        order.setStatus("PENDING");
        order.setOrderDate(LocalDateTime.of(2026, 10, 24, 10, 0));
        order.setTotalWeight(new BigDecimal("12.50"));
        return order;
    }

    @Test
    void shouldFindAllOrders() {
        Customer customer = createCustomer();
        Order order = createOrder(customer);
        when(orderRepository.findAll()).thenReturn(List.of(order));

        List<OrderResponse> responses = orderService.findAll();

        assertEquals(1, responses.size());
        assertEquals(10L, responses.get(0).id());
        assertEquals(1L, responses.get(0).customerId());
        assertEquals("Carrefour Paris", responses.get(0).customerName());
        assertEquals("PENDING", responses.get(0).status());
        assertEquals(new BigDecimal("12.50"), responses.get(0).totalWeight());
    }

    @Test
    void shouldFindOrderById() {
        Customer customer = createCustomer();
        Order order = createOrder(customer);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.findById(10L);

        assertEquals(10L, response.id());
        assertEquals(1L, response.customerId());
        assertEquals("Carrefour Paris", response.customerName());
        assertEquals("PENDING", response.status());
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.findById(999L)
        );

        assertEquals("Order with id 999 not found", exception.getMessage());
    }

    @Test
    void shouldCreateOrder() {
        Customer customer = createCustomer();
        CreateOrderRequest request = new CreateOrderRequest(
                1L,
                new BigDecimal("20.00")
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order saved = invocation.getArgument(0);
            saved.setId(15L);
            saved.setOrderDate(LocalDateTime.of(2026, 10, 24, 10, 0));
            return saved;
        });

        OrderResponse response = orderService.create(request);

        assertEquals(15L, response.id());
        assertEquals(1L, response.customerId());
        assertEquals("Carrefour Paris", response.customerName());
        assertEquals("PENDING", response.status());
        assertEquals(new BigDecimal("20.00"), response.totalWeight());
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingOrderForUnknownCustomer() {
        CreateOrderRequest request = new CreateOrderRequest(
                999L,
                new BigDecimal("10.00")
        );

        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.create(request)
        );

        assertEquals("Customer with id 999 not found", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldUpdateOrder() {
        Customer customer = createCustomer();
        Order existingOrder = createOrder(customer);
        UpdateOrderRequest request = new UpdateOrderRequest(
                1L,
                new BigDecimal("30.00")
        );

        when(orderRepository.findById(10L)).thenReturn(Optional.of(existingOrder));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.update(10L, request);

        assertEquals(10L, response.id());
        assertEquals(new BigDecimal("30.00"), response.totalWeight());
        assertEquals("PENDING", response.status());
        verify(orderRepository).save(existingOrder);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingUnknownOrder() {
        UpdateOrderRequest request = new UpdateOrderRequest(
                1L,
                new BigDecimal("30.00")
        );

        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.update(999L, request)
        );

        assertEquals("Order with id 999 not found", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingOrderWithUnknownCustomer() {
        Customer customer = createCustomer();
        Order order = createOrder(customer);

        UpdateOrderRequest request = new UpdateOrderRequest(
                999L,
                new BigDecimal("30.00")
        );

        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.update(10L, request)
        );

        assertEquals("Customer with id 999 not found", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldUpdateOrderStatus() {
        Customer customer = createCustomer();
        Order order = createOrder(customer);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.updateStatus(10L, "CONFIRMED");

        assertEquals("CONFIRMED", response.status());
    }

    @Test
    void shouldAllowPendingOrderToBeCancelled() {
        Customer customer = createCustomer();
        Order order = createOrder(customer);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.updateStatus(10L, "CANCELLED");

        assertEquals("CANCELLED", response.status());
    }

    @Test
    void shouldRejectTransitionFromCancelledToConfirmed() {
        Customer customer = createCustomer();
        Order order = createOrder(customer);
        order.setStatus("CANCELLED");
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        assertThrows(
                    BusinessRuleException.class,
                    () -> orderService.updateStatus(10L, "CONFIRMED")
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldRejectTransitionFromCancelledToPending() {
        Customer customer = createCustomer();
        Order order = createOrder(customer);
        order.setStatus("CANCELLED");
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        assertThrows(
            BusinessRuleException.class,
            () -> orderService.updateStatus(10L, "PENDING")

        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldRejectInvalidOrderStatus() {
        Customer customer = createCustomer();
        Order order = createOrder(customer);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateStatus(10L, "INVALID")
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldDeleteOrderWhenItHasNoDelivery() {
        Customer customer = createCustomer();
        Order order = createOrder(customer);

        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(orderRepository.hasDelivery(10L)).thenReturn(false);

        orderService.deleteById(10L);

        verify(orderRepository).hasDelivery(10L);
        verify(orderRepository).delete(order);
    }

    @Test
    void shouldRejectDeletingOrderLinkedToDelivery() {
        Customer customer = createCustomer();
        Order order = createOrder(customer);

        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(orderRepository.hasDelivery(10L)).thenReturn(true);

        BusinessRuleException exception = assertThrows(
            BusinessRuleException.class,
            () -> orderService.deleteById(10L)
        );

        assertEquals(
                "Cannot delete order with id 10 because it is linked to a delivery",
                exception.getMessage()
        );
        verify(orderRepository).hasDelivery(10L);
        verify(orderRepository, never()).delete(any(Order.class));
    }

    @Test
    void shouldThrowExceptionWhenDeletingUnknownOrder() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.deleteById(999L)
        );

        assertEquals("Order with id 999 not found", exception.getMessage());
        verify(orderRepository, never()).hasDelivery(any());
        verify(orderRepository, never()).delete(any(Order.class));
    }
}
