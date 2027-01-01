package com.bankflow.customer.security;

public record AuthenticatedUser(
        Long userId,
        String email
) {
}
