package com.fleetops.customer.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.customer.dto.CreateCustomerRequest;
import com.fleetops.customer.dto.CustomerResponse;
import com.fleetops.customer.dto.UpdateCustomerRequest;
import com.fleetops.customer.entity.Customer;
import com.fleetops.customer.repository.CustomerRepository;
import com.fleetops.order.repository.OrderRepository;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public CustomerService(
        CustomerRepository customerRepository,
        OrderRepository orderRepository
    ) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    public List<CustomerResponse> findAll() {
        return customerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CustomerResponse findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer with id " + id + " not found"
                ));

        return toResponse(customer);
    }

    public CustomerResponse create(CreateCustomerRequest request) {

        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());

        Customer savedCustomer = customerRepository.save(customer);

        return toResponse(savedCustomer);
    }

    public CustomerResponse update(
            Long id,
            UpdateCustomerRequest request
    ) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer with id " + id + " not found"
                ));

        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());

        Customer updatedCustomer = customerRepository.save(customer);

        return toResponse(updatedCustomer);
    }

    public void deleteById(Long id) {

        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Customer with id " + id + " not found"
            );
        }

        if (orderRepository.existsByCustomerId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete customer with id " + id
                            + " because it has associated orders"
            );
        }

        customerRepository.deleteById(id);
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getCreatedAt()
        );
    }
}