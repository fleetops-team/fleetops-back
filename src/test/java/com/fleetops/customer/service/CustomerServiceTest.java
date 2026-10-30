package com.fleetops.customer.service;

import com.fleetops.customer.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.fleetops.customer.dto.CustomerResponse;
import com.fleetops.customer.entity.Customer;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import com.fleetops.common.exception.ResourceNotFoundException;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.fleetops.customer.dto.CreateCustomerRequest;
import static org.mockito.ArgumentMatchers.any;
import com.fleetops.customer.dto.UpdateCustomerRequest;
import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.order.repository.OrderRepository;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private OrderRepository orderRepository;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService(customerRepository, orderRepository);
    }
    @Test
    void shouldFindCustomerById() {

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Carrefour Paris");
        customer.setEmail("contact@carrefour.fr");
        customer.setPhone("0145000001");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        CustomerResponse response = customerService.findById(1L);

        assertEquals(1L, response.id());
        assertEquals("Carrefour Paris", response.name());
        assertEquals("contact@carrefour.fr", response.email());
        assertEquals("0145000001", response.phone());
    }
    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {

        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.findById(999L)
        );

        assertEquals(
                "Customer with id 999 not found",
                exception.getMessage()
        );
    }
    @Test
    void shouldCreateCustomer() {

        CreateCustomerRequest request = new CreateCustomerRequest(
                "IKEA Paris",
                "contact@ikea.fr",
                "0145000010"
        );

        Customer savedCustomer = new Customer();
        savedCustomer.setId(5L);
        savedCustomer.setName("IKEA Paris");
        savedCustomer.setEmail("contact@ikea.fr");
        savedCustomer.setPhone("0145000010");

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(savedCustomer);

        CustomerResponse response = customerService.create(request);

        assertEquals(5L, response.id());
        assertEquals("IKEA Paris", response.name());
        assertEquals("contact@ikea.fr", response.email());
        assertEquals("0145000010", response.phone());
    }
    @Test
    void shouldUpdateCustomer() {

        Customer existingCustomer = new Customer();
        existingCustomer.setId(1L);
        existingCustomer.setName("Carrefour Paris");
        existingCustomer.setEmail("contact@carrefour.fr");
        existingCustomer.setPhone("0145000001");

        UpdateCustomerRequest request = new UpdateCustomerRequest(
                "Carrefour Updated",
                "updated@carrefour.fr",
                "0199999999"
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(existingCustomer));

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response = customerService.update(1L, request);

        assertEquals(1L, response.id());
        assertEquals("Carrefour Updated", response.name());
        assertEquals("updated@carrefour.fr", response.email());
        assertEquals("0199999999", response.phone());
    }
    @Test
    void shouldThrowExceptionWhenUpdatingCustomerNotFound() {

        UpdateCustomerRequest request = new UpdateCustomerRequest(
                "Unknown Customer",
                "unknown@fleetops.com",
                "0100000000"
        );

        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.update(999L, request)
        );

        assertEquals(
                "Customer with id 999 not found",
                exception.getMessage()
        );
    }


    @Test
    void shouldDeleteCustomer() {

        when(customerRepository.existsById(1L))
                .thenReturn(true);

        customerService.deleteById(1L);

        verify(customerRepository).deleteById(1L);
    }


    @Test
    void shouldThrowExceptionWhenDeletingCustomerNotFound() {

        when(customerRepository.existsById(999L))
                .thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.deleteById(999L)
        );

        assertEquals(
                "Customer with id 999 not found",
                exception.getMessage()
        );
    }

    @Test
    void shouldNotDeleteCustomerWithOrders() {

            when(customerRepository.existsById(1L))
                            .thenReturn(true);

            when(orderRepository.existsByCustomerId(1L))
                            .thenReturn(true);

            BusinessRuleException exception = assertThrows(
                            BusinessRuleException.class,
                            () -> customerService.deleteById(1L));

            assertEquals(
                            "Cannot delete customer with id 1 because it has associated orders",
                            exception.getMessage());

            org.mockito.Mockito.verify(
                            customerRepository,
                            org.mockito.Mockito.never()).deleteById(1L);
    }
}
