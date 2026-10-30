
package com.fleetops.order.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.customer.entity.Customer;
import com.fleetops.customer.repository.CustomerRepository;
import com.fleetops.order.dto.CreateOrderRequest;
import com.fleetops.order.dto.OrderResponse;
import com.fleetops.order.dto.UpdateOrderRequest;
import com.fleetops.order.entity.Order;
import com.fleetops.order.repository.OrderRepository;

@Service
@Transactional
public class OrderService {

    private static final Set<String> ALLOWED_STATUSES =
            Set.of("PENDING", "CONFIRMED", "CANCELLED");

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = Map.of(
            "PENDING", Set.of("CONFIRMED", "CANCELLED"),
            "CONFIRMED", Set.of("CANCELLED"),
            "CANCELLED", Set.of()
    );

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public OrderService(
            OrderRepository orderRepository,
            CustomerRepository customerRepository
    ) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orderRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return toResponse(getOrder(id));
    }

    public OrderResponse create(CreateOrderRequest request) {
        Customer customer = getCustomer(request.customerId());

        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus("PENDING");
        order.setTotalWeight(request.totalWeight());

        return toResponse(orderRepository.save(order));
    }

    public OrderResponse update(Long id, UpdateOrderRequest request) {
        Order order = getOrder(id);
        Customer customer = getCustomer(request.customerId());

        order.setCustomer(customer);
        order.setTotalWeight(request.totalWeight());

        return toResponse(orderRepository.save(order));
    }

    public OrderResponse updateStatus(Long id, String status) {
        Order order = getOrder(id);

        if (status == null || !ALLOWED_STATUSES.contains(status)) {
            throw new IllegalArgumentException(
                    "Status must be PENDING, CONFIRMED or CANCELLED"
            );
        }

        String currentStatus = order.getStatus();

        if (currentStatus == null
                || !ALLOWED_TRANSITIONS
                        .getOrDefault(currentStatus, Set.of())
                        .contains(status)) {
            throw new BusinessRuleException(
                "Transition from " + currentStatus + " to " + status
                    + " is not allowed"
        );
        }

        order.setStatus(status);

        return toResponse(orderRepository.save(order));
    }

    public void deleteById(Long id) {
        Order order = getOrder(id);

        if (orderRepository.hasDelivery(id)) {
            throw new BusinessRuleException(
                "Cannot delete order with id " + id
                    + " because it is linked to a delivery"
         );
        }

        orderRepository.delete(order);
    }

    private Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order with id " + id + " not found"
                ));
    }

    private Customer getCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer with id " + customerId + " not found"
                ));
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getName(),
                order.getStatus(),
                order.getOrderDate(),
                order.getTotalWeight()
        );
    }
}
