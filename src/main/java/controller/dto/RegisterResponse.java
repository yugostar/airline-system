package com.aviation.airline_system.controller.dto;

import java.util.Set;

public record RegisterResponse(
        Long id,
        String username,
        Set<String> roles
) {
}
