package com.smarteats.user.dto;

import com.smarteats.user.entity.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String name,
        String email,
        String phone,
        Role role,
        boolean active,
        LocalDateTime createdAt
        // passwordHash intentionally excluded — never expose it
) {
}
