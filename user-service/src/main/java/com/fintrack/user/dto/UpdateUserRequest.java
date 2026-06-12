package com.fintrack.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateUserRequest(

        @Size(max = 100, message = "First name must be 100 characters or fewer")
        String firstName,

        @Size(max = 100, message = "Last name must be 100 characters or fewer")
        String lastName
) {}
