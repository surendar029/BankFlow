package dev.project.auth_service.auth;

import dev.project.auth_service.user.UserEntity;

import java.time.Instant;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        String role,
        boolean active,
        Instant createdAt
) {
    public static UserProfileResponse from(UserEntity user) {
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                "ROLE_" + user.getUserRole().name(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
