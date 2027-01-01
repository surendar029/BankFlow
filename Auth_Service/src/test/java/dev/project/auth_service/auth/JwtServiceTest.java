package dev.project.auth_service.auth;

import dev.project.auth_service.user.UserEntity;
import dev.project.auth_service.user.UserRole;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "V5qP9kL2xN8rJ4mT7wY3eH6aF1zC0dRsQ8uB5gNvLpX9cMk2tHy7fJe4iAoW6nZd";

    @Test
    void generateAndParseTokenIncludesExpectedClaimsAndAuthorities() {
        JwtService jwtService = new JwtService(TEST_SECRET, 900_000L);
        Instant createdAt = Instant.parse("2026-12-01T10:00:00Z");
        UserEntity user = UserEntity.builder()
                .id(42L)
                .username("alex.mercer")
                .email("alex.mercer@bankflow.io")
                .password("encoded-password")
                .userRole(UserRole.ADMIN)
                .createdAt(createdAt)
                .build();

        String token = jwtService.generateToken(user);
        Claims claims = jwtService.parseClaims(token);
        List<GrantedAuthority> authorities = jwtService.extractAuthorities(claims);

        assertThat(claims.getSubject()).isEqualTo("alex.mercer@bankflow.io");
        assertThat(claims.get("userId", Long.class)).isEqualTo(42L);
        assertThat(claims.get("username", String.class)).isEqualTo("alex.mercer");
        assertThat(claims.get("userCreatedAt", String.class)).isEqualTo("2026-12-01T10:00:00Z");
        assertThat(authorities).extracting(GrantedAuthority::getAuthority).containsExactly("ROLE_ADMIN");
        assertThat(jwtService.getExpirationSeconds()).isEqualTo(900L);
    }

    @Test
    void constructorRejectsShortSecret() {
        assertThatThrownBy(() -> new JwtService("too-short-secret", 900_000L))
                .isInstanceOf(IllegalStateException.class);
    }
}
