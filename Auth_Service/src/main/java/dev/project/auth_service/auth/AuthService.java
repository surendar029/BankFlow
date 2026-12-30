package dev.project.auth_service.auth;

import dev.project.auth_service.exception.EmailAlreadyRegisteredException;
import dev.project.auth_service.user.UserEntity;
import dev.project.auth_service.user.UserRepository;
import dev.project.auth_service.user.UserRole;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public TokenResponse registerUser(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException("Email '" + normalizedEmail + "' is already taken");
        }

        String resolvedUsername = resolveUsername(request.username(), normalizedEmail);
        String encodedPassword = passwordEncoder.encode(request.password());

        UserEntity user = UserEntity.builder()
                .username(resolvedUsername)
                .email(normalizedEmail)
                .password(encodedPassword)
                .userRole(UserRole.USER)
                .build();

        UserEntity savedUser = userRepository.save(user);
        return issueToken(savedUser);
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        UserEntity user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found!"));
        return issueToken(user);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        UserEntity user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found!"));
        return UserProfileResponse.from(user);
    }

    private TokenResponse issueToken(UserEntity user) {
        String token = jwtService.generateToken(user);
        return TokenResponse.bearer(token, jwtService.getExpirationSeconds());
    }

    private String resolveUsername(String requestedUsername, String normalizedEmail) {
        if (requestedUsername != null && !requestedUsername.isBlank()) {
            String trimmed = requestedUsername.trim();
            if (userRepository.existsByUsername(trimmed)) {
                throw new EmailAlreadyRegisteredException("Username '" + trimmed + "' is already taken");
            }
            return trimmed;
        }

        String localPart = normalizedEmail.split("@")[0];
        String candidate = localPart.isBlank() ? "user" : localPart;
        if (!userRepository.existsByUsername(candidate)) {
            return candidate;
        }
        return candidate + "_" + UUID.randomUUID().toString().substring(0, 8);
    }
}
