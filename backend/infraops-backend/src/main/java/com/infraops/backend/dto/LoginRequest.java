package com.infraops.backend.dto;

public record LoginRequest(
        String email,
        String password
) {
}