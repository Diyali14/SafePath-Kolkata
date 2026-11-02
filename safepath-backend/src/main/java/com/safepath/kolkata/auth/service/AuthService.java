package com.safepath.kolkata.auth.service;

import com.safepath.kolkata.auth.dto.AuthResponse;
import com.safepath.kolkata.auth.dto.LoginRequest;
import com.safepath.kolkata.auth.dto.LogoutRequest;
import com.safepath.kolkata.auth.dto.RefreshTokenRequest;
import com.safepath.kolkata.auth.dto.RegisterRequest;
import com.safepath.kolkata.common.exception.DuplicateResourceException;
import com.safepath.kolkata.common.exception.UnauthorizedException;
import com.safepath.kolkata.common.security.JwtTokenProvider;
import com.safepath.kolkata.user.dto.UserProfileResponse;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.entity.UserRole;
import com.safepath.kolkata.user.entity.UserSession;
import com.safepath.kolkata.user.repository.UserRepository;
import com.safepath.kolkata.user.repository.UserSessionRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String cleanEmail = request.getEmail().toLowerCase().trim();
        String cleanPhone = request.getPhone().trim();

        if (userRepository.existsByEmail(cleanEmail)) {
            throw new DuplicateResourceException("An account is already registered with this email address");
        }
        if (userRepository.existsByPhone(cleanPhone)) {
            throw new DuplicateResourceException("An account is already registered with this phone number");
        }

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(cleanEmail)
                .phone(cleanPhone)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.USER)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("Registered new user with id: {}", savedUser.getId());

        return createAuthSession(savedUser);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String cleanEmail = request.getEmail().toLowerCase().trim();

        User user = userRepository.findByEmail(cleanEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Failed login attempt for email: {}", cleanEmail);
            throw new BadCredentialsException("Invalid email or password");
        }

        if (!user.isEnabled()) {
            throw new UnauthorizedException("Your account has been deactivated. Please contact support.");
        }

        log.info("User logged in successfully: {}", user.getId());
        return createAuthSession(user);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String rawToken = request.getRefreshToken();
        String tokenHash = tokenProvider.hashToken(rawToken);

        UserSession session = userSessionRepository.findByRefreshTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!session.isValid()) {
            throw new UnauthorizedException("Refresh token is expired or revoked. Please log in again.");
        }

        User user = session.getUser();
        if (!user.isEnabled()) {
            throw new UnauthorizedException("User account is disabled");
        }

        // Token rotation: Revoke current session
        session.setRevokedAt(Instant.now());
        userSessionRepository.save(session);

        // Issue new session
        return createAuthSession(user);
    }

    @Transactional
    public void logout(LogoutRequest request) {
        String tokenHash = tokenProvider.hashToken(request.getRefreshToken());
        userSessionRepository.findByRefreshTokenHash(tokenHash).ifPresent(session -> {
            session.setRevokedAt(Instant.now());
            userSessionRepository.save(session);
            log.info("Session revoked for user: {}", session.getUser().getId());
        });
    }

    private AuthResponse createAuthSession(User user) {
        String accessToken = tokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());
        String rawRefreshToken = tokenProvider.generateRefreshToken();
        String hashedRefreshToken = tokenProvider.hashToken(rawRefreshToken);

        Instant expiresAt = Instant.now().plusMillis(tokenProvider.getRefreshTokenExpirationMs());

        UserSession session = UserSession.builder()
                .user(user)
                .refreshTokenHash(hashedRefreshToken)
                .expiresAt(expiresAt)
                .build();

        userSessionRepository.save(session);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefreshToken)
                .tokenType("Bearer")
                .expiresIn(900L) // 15 mins
                .user(UserProfileResponse.from(user))
                .build();
    }
}
