package com.ecommerce.user.dto;

public record UserDto(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName
) {
}
