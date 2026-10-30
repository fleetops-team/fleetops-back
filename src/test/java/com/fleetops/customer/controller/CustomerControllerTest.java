package com.fleetops.customer.controller;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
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

import com.fleetops.common.exception.GlobalExceptionHandler;
import com.fleetops.common.exception.BusinessRuleException;
import com.fleetops.common.exception.ResourceNotFoundException;
import com.fleetops.customer.dto.CreateCustomerRequest;
import com.fleetops.customer.dto.CustomerResponse;
import com.fleetops.customer.dto.UpdateCustomerRequest;
import com.fleetops.customer.service.CustomerService;

class CustomerControllerTest {

    private MockMvc mockMvc;
    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = mock(CustomerService.class);

        CustomerController customerController =
                new CustomerController(customerService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(customerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldGetCustomerById() throws Exception {

        CustomerResponse response = new CustomerResponse(
                1L,
                "Carrefour Paris",
                "contact@carrefour.fr",
                "0145000001",
                LocalDateTime.now()
        );

        when(customerService.findById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Carrefour Paris"))
                .andExpect(jsonPath("$.email").value("contact@carrefour.fr"))
                .andExpect(jsonPath("$.phone").value("0145000001"));
    }
    @Test
    void shouldReturn404WhenCustomerNotFound() throws Exception {

        when(customerService.findById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Customer with id 999 not found"
                ));

        mockMvc.perform(get("/api/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Customer with id 999 not found"));
    }
    @Test
    void shouldCreateCustomer() throws Exception {

        CustomerResponse response = new CustomerResponse(
                5L,
                "IKEA Paris",
                "contact@ikea.fr",
                "0145000010",
                LocalDateTime.now()
        );

        when(customerService.create(any(CreateCustomerRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/customers")
                        .contentType("application/json")
                        .content("""
                            {
                              "name": "IKEA Paris",
                              "email": "contact@ikea.fr",
                              "phone": "0145000010"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("IKEA Paris"))
                .andExpect(jsonPath("$.email").value("contact@ikea.fr"))
                .andExpect(jsonPath("$.phone").value("0145000010"));
    }
    @Test
    void shouldReturn400WhenCustomerDataIsInvalid() throws Exception {

        mockMvc.perform(post("/api/customers")
                        .contentType("application/json")
                        .content("""
                            {
                              "name": "",
                              "email": "mauvais-email",
                              "phone": "0145000011"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name")
                        .value("Customer name is required"))
                .andExpect(jsonPath("$.errors.email")
                        .value("Email must be valid"));
    }
    @Test
    void shouldUpdateCustomer() throws Exception {

        CustomerResponse response = new CustomerResponse(
                1L,
                "Carrefour Updated",
                "updated@carrefour.fr",
                "0199999999",
                LocalDateTime.now()
        );

        when(customerService.update(
                org.mockito.ArgumentMatchers.eq(1L),
                any(UpdateCustomerRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/customers/1")
                        .contentType("application/json")
                        .content("""
                            {
                              "name": "Carrefour Updated",
                              "email": "updated@carrefour.fr",
                              "phone": "0199999999"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Carrefour Updated"))
                .andExpect(jsonPath("$.email").value("updated@carrefour.fr"))
                .andExpect(jsonPath("$.phone").value("0199999999"));
    }
    @Test
    void shouldReturn404WhenUpdatingCustomerNotFound() throws Exception {

        when(customerService.update(
                org.mockito.ArgumentMatchers.eq(999L),
                any(UpdateCustomerRequest.class)
        )).thenThrow(new ResourceNotFoundException(
                "Customer with id 999 not found"
        ));

        mockMvc.perform(put("/api/customers/999")
                        .contentType("application/json")
                        .content("""
                            {
                              "name": "Unknown Customer",
                              "email": "unknown@fleetops.com",
                              "phone": "0100000000"
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Customer with id 999 not found"));
    }
    @Test
    void shouldDeleteCustomer() throws Exception {

        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent());
    }
    @Test
    void shouldReturn404WhenDeletingCustomerNotFound() throws Exception {

        org.mockito.Mockito.doThrow(
                new ResourceNotFoundException(
                        "Customer with id 999 not found"
                )
        ).when(customerService).deleteById(999L);

        mockMvc.perform(delete("/api/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Customer with id 999 not found"));
    }

    @Test
    void shouldReturn400WhenCreatingCustomerWithInvalidPhone() throws Exception {

        mockMvc.perform(post("/api/customers")
                        .contentType("application/json")
                        .content("""
                            {
                              "name": "Test Customer",
                              "email": "test@fleetops.com",
                              "phone": "abcdefgh"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.phone")
                        .value("Phone number format is invalid"));
    }

    @Test
    void shouldReturn400WhenUpdatingCustomerWithInvalidPhone() throws Exception {

        mockMvc.perform(put("/api/customers/1")
                        .contentType("application/json")
                        .content("""
                            {
                              "name": "Test Customer",
                              "email": "test@fleetops.com",
                              "phone": "invalid-phone"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.phone")
                        .value("Phone number format is invalid"));
    }

        @Test
        void shouldReturn500WithoutExposingTechnicalDetails() throws Exception {
                when(customerService.findById(1L))
                                .thenThrow(new RuntimeException("Sensitive database details"));

                mockMvc.perform(get("/api/customers/1"))
                                .andExpect(status().isInternalServerError())
                                .andExpect(jsonPath("$.status").value(500))
                                .andExpect(jsonPath("$.message")
                                                .value("An unexpected server error occurred"))
                                .andExpect(jsonPath("$.errors").doesNotExist());
        }

        @Test
        void shouldReturn405ForUnsupportedHttpMethod() throws Exception {

                mockMvc.perform(patch("/api/customers/1"))
                                .andExpect(status().isMethodNotAllowed());
        }

        @Test
        void shouldReturn400ForMalformedJson() throws Exception {

                mockMvc.perform(post("/api/customers")
                                .contentType("application/json")
                                .content("{ invalid json }"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void shouldReturn409WhenDeletingCustomerWithOrders() throws Exception {

                org.mockito.Mockito.doThrow(
                                new BusinessRuleException(
                                                "Cannot delete customer with id 1 because it has associated orders"))
                                .when(customerService).deleteById(1L);

                mockMvc.perform(delete("/api/customers/1"))
                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.status").value(409))
                                .andExpect(jsonPath("$.message").value(
                                                "Cannot delete customer with id 1 because it has associated orders"));
        }
}
