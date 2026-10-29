
package com.fleetops.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateCustomerRequest(

        @NotBlank(message = "Customer name is required")
        @Size(max = 150, message = "Customer name must not exceed 150 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        @Size(max = 30, message = "Phone must not exceed 30 characters")
        @Pattern(
                regexp = "^\\+?[0-9][0-9 -]{7,28}$",
                message = "Phone number format is invalid"
        )
        String phone

) {
}
