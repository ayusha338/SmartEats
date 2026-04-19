package com.smarteats.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateUserRequest (
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name        // only name is updatable — email/role change via separate flows
){}
