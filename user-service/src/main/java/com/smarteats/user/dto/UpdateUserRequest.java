package com.smarteats.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateUserRequest (
        @Size(min = 2, max = 100)
        String name        // only name is updatable — email/role change via separate flows
){}
