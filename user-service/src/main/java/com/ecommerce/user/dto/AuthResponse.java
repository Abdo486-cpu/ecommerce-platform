package com.ecommerce.user.dto;

public record AuthResponse(
        String token,
        Long userId,
        String username
) {
}
