package dev.project.auth_service.auth;

import dev.project.auth_service.exception.EmailAlreadyRegisteredException;
import dev.project.auth_service.user.UserEntity;
import dev.project.auth_service.user.UserRepository;
import dev.project.auth_service.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;

    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                "V5qP9kL2xN8rJ4mT7wY3eH6aF1zC0dRsQ8uB5gNvLpX9cMk2tHy7fJe4iAoW6nZd",
                900_000L
        );
        authService = new AuthService(userRepository, passwordEncoder, authenticationManager, jwtService);
    }

    @Test
    void registerUserDerivesUsernameWhenOmittedAndReturnsToken() {
        when(userRepository.existsByEmail("alex.mercer@bankflow.io")).thenReturn(false);
        when(userRepository.existsByUsername("alex.mercer")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass1!")).thenReturn("hashed-pass");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> {
            UserEntity saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        TokenResponse response = authService.registerUser(
                new RegisterRequest(null, "  Alex.Mercer@BankFlow.io ", "StrongPass1!")
        );

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("alex.mercer@bankflow.io");
        assertThat(captor.getValue().getUsername()).isEqualTo("alex.mercer");
        assertThat(captor.getValue().isActive()).isTrue();
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isEqualTo(900L);
        assertThat(jwtService.parseClaims(response.accessToken()).getSubject())
                .isEqualTo("alex.mercer@bankflow.io");
    }

    @Test
    void registerUserThrowsWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail("alex@bankflow.io")).thenReturn(true);

        assertThatThrownBy(() -> authService.registerUser(
                new RegisterRequest("alex", "alex@bankflow.io", "StrongPass1!")
        )).isInstanceOf(EmailAlreadyRegisteredException.class);
    }

    @Test
    void loginAuthenticatesAndIssuesJwt() {
        UserEntity user = UserEntity.builder()
                .id(7L)
                .username("alex")
                .email("alex@bankflow.io")
                .password("hashed-pass")
                .userRole(UserRole.USER)
                .build();
        when(userRepository.findByEmail("alex@bankflow.io")).thenReturn(Optional.of(user));

        TokenResponse response = authService.login(new LoginRequest("Alex@BankFlow.io", "StrongPass1!"));

        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken("alex@bankflow.io", "StrongPass1!")
        );
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(jwtService.parseClaims(response.accessToken()).getSubject()).isEqualTo("alex@bankflow.io");
    }
}
