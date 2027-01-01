package com.bankflow.corebanking.security;

import java.time.Instant;

public record AuthenticatedUser(
        Long userId,
        String email,
        Instant userCreatedAt
) {
}
