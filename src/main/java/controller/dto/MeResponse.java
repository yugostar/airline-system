package com.aviation.airline_system.controller.dto;

import java.util.Set;

public record MeResponse(
        String username,
        Set<String> roles
) {
}
