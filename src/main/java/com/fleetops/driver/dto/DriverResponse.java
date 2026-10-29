package com.fleetops.driver.dto;

public record DriverResponse(
        Long id,
        String firstName,
        String lastName,
        String phone,
        String licenseNumber,
        boolean available
) {
}