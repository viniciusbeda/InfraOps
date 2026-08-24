package com.infraops.backend.dto;

public record LoginResponse(
        String token,
        String type
) {
}