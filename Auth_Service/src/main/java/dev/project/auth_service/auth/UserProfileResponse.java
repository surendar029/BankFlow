package dev.project.auth_service.auth;

import dev.project.auth_service.user.UserEntity;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        String role,
        boolean active
) {
    public static UserProfileResponse from(UserEntity user) {
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                "ROLE_" + user.getUserRole().name(),
                user.isActive()
        );
    }
}
