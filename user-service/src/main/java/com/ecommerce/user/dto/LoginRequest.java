package com.ecommerce.user.dto;

public record LoginRequest(
        String username,
        String password
) {
}
