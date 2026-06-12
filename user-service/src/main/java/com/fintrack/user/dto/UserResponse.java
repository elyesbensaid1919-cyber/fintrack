package com.fintrack.user.dto;

import com.fintrack.user.entity.User;
import java.time.Instant;

public record UserResponse(
        String  id,
        String  email,
        String  firstName,
        String  lastName,
        Instant createdAt,
        Instant updatedAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
