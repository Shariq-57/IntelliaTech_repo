package com.example.demo.dto.response;

import com.example.demo.enums.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        Role role,
        boolean isActive,
        LocalDateTime createdAt
) {
}