package com.safepath.kolkata.auth;

import com.safepath.kolkata.auth.dto.*;
import com.safepath.kolkata.auth.service.AuthService;
import com.safepath.kolkata.common.exception.DuplicateResourceException;
import com.safepath.kolkata.common.exception.UnauthorizedException;
import com.safepath.kolkata.common.security.JwtTokenProvider;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.entity.UserRole;
import com.safepath.kolkata.user.entity.UserSession;
import com.safepath.kolkata.user.repository.UserRepository;
import com.safepath.kolkata.user.repository.UserSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserSessionRepository userSessionRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, userSessionRepository, passwordEncoder, tokenProvider);
    }

    @Test
    @DisplayName("Should successfully register a new user and generate auth session")
    void testRegisterSuccess() {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Rupa Sen")
                .email("rupa.sen@safepath.org")
                .phone("+919830111222")
                .password("SafeP@ss123")
                .build();

        when(userRepository.existsByEmail("rupa.sen@safepath.org")).thenReturn(false);
        when(userRepository.existsByPhone("+919830111222")).thenReturn(false);
        when(passwordEncoder.encode("SafeP@ss123")).thenReturn("encoded_pass");

        UUID generatedId = UUID.randomUUID();
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(generatedId);
            u.setCreatedAt(Instant.now());
            u.setUpdatedAt(Instant.now());
            return u;
        });

        when(tokenProvider.generateAccessToken(eq(generatedId), eq("rupa.sen@safepath.org"), eq("USER")))
                .thenReturn("mock_jwt_access_token");
        when(tokenProvider.generateRefreshToken()).thenReturn("mock_refresh_token");
        when(tokenProvider.hashToken("mock_refresh_token")).thenReturn("mock_refresh_hash");
        when(tokenProvider.getRefreshTokenExpirationMs()).thenReturn(604800000L);

        AuthResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("mock_jwt_access_token");
        assertThat(response.getRefreshToken()).isEqualTo("mock_refresh_token");
        assertThat(response.getUser().getEmail()).isEqualTo("rupa.sen@safepath.org");

        verify(userSessionRepository).save(any(UserSession.class));
    }

    @Test
    @DisplayName("Should reject duplicate email registration")
    void testRegisterDuplicateEmail() {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Rupa Sen")
                .email("existing@safepath.org")
                .phone("+919830111222")
                .password("SafeP@ss123")
                .build();

        when(userRepository.existsByEmail("existing@safepath.org")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already registered with this email");
    }

    @Test
    @DisplayName("Should successfully login with valid credentials")
    void testLoginSuccess() {
        LoginRequest request = LoginRequest.builder()
                .email("rupa.sen@safepath.org")
                .password("SafeP@ss123")
                .build();

        User user = User.builder()
                .id(UUID.randomUUID())
                .fullName("Rupa Sen")
                .email("rupa.sen@safepath.org")
                .phone("+919830111222")
                .passwordHash("encoded_pass")
                .role(UserRole.USER)
                .enabled(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        when(userRepository.findByEmail("rupa.sen@safepath.org")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("SafeP@ss123", "encoded_pass")).thenReturn(true);
        when(tokenProvider.generateAccessToken(any(), any(), any())).thenReturn("access_token");
        when(tokenProvider.generateRefreshToken()).thenReturn("refresh_token");
        when(tokenProvider.hashToken(anyString())).thenReturn("hashed_token");

        AuthResponse response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("access_token");
    }

    @Test
    @DisplayName("Should reject login with invalid password")
    void testLoginInvalidPassword() {
        LoginRequest request = LoginRequest.builder()
                .email("rupa.sen@safepath.org")
                .password("WrongPass")
                .build();

        User user = User.builder()
                .id(UUID.randomUUID())
                .email("rupa.sen@safepath.org")
                .passwordHash("encoded_pass")
                .enabled(true)
                .build();

        when(userRepository.findByEmail("rupa.sen@safepath.org")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPass", "encoded_pass")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessageContaining("Invalid email or password");
    }

    @Test
    @DisplayName("Should rotate refresh token on valid refresh request")
    void testRefreshTokenRotation() {
        RefreshTokenRequest request = RefreshTokenRequest.builder()
                .refreshToken("old_valid_token")
                .build();

        User user = User.builder()
                .id(UUID.randomUUID())
                .email("rupa.sen@safepath.org")
                .role(UserRole.USER)
                .enabled(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        UserSession session = UserSession.builder()
                .id(UUID.randomUUID())
                .user(user)
                .refreshTokenHash("old_hash")
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        when(tokenProvider.hashToken("old_valid_token")).thenReturn("old_hash");
        when(userSessionRepository.findByRefreshTokenHash("old_hash")).thenReturn(Optional.of(session));
        when(tokenProvider.generateAccessToken(any(), any(), any())).thenReturn("new_access_token");
        when(tokenProvider.generateRefreshToken()).thenReturn("new_refresh_token");
        when(tokenProvider.hashToken("new_refresh_token")).thenReturn("new_hash");

        AuthResponse response = authService.refreshToken(request);

        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("new_access_token");
        assertThat(session.isRevoked()).isTrue();
    }
}
