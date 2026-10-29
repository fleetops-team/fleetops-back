package com.fleetops.driver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateDriverRequest(

        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must not exceed 100 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must not exceed 100 characters")
        String lastName,

        @Pattern(
                regexp = "^0[1-9]\\d{8}$",
                message = "Phone must be a valid French number, e.g. 0612345678"
        )
        String phone,

        @NotBlank(message = "License number is required")
        @Pattern(
                regexp = "^DRV-\\d{3,6}$",
                message = "License number must follow the format DRV-123"
        )
        String licenseNumber,

        @NotNull(message = "Availability is required")
        Boolean available

) {
}