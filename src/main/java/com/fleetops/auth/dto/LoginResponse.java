package com.fleetops.auth.dto;

public record LoginResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String role
) {
}
