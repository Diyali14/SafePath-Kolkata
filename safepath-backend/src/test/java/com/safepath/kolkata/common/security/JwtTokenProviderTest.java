package com.safepath.kolkata.common.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;
    private final String secret = "SafePathKolkataSuperSecretKeyForJwtAuthenticationMustBeAtLeast256BitsLong2026!";

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider(secret, 60000L, 3600000L);
    }

    @Test
    @DisplayName("Should generate, validate, and parse claims from JWT access token")
    void testGenerateAndValidateToken() {
        UUID userId = UUID.randomUUID();
        String email = "test.user@safepathkolkata.org";
        String role = "USER";

        String token = tokenProvider.generateAccessToken(userId, email, role);

        assertThat(token).isNotBlank();
        assertThat(tokenProvider.validateToken(token)).isTrue();
        assertThat(tokenProvider.getUserIdFromToken(token)).isEqualTo(userId);
    }

    @Test
    @DisplayName("Should generate opaque refresh tokens and produce deterministic SHA-256 hashes")
    void testRefreshTokenHashing() {
        String refreshToken = tokenProvider.generateRefreshToken();

        assertThat(refreshToken).isNotBlank();

        String hash1 = tokenProvider.hashToken(refreshToken);
        String hash2 = tokenProvider.hashToken(refreshToken);

        assertThat(hash1).isNotBlank();
        assertThat(hash1).hasSize(64); // SHA-256 hex is 64 chars
        assertThat(hash1).isEqualTo(hash2);
    }

    @Test
    @DisplayName("Should reject malformed JWT token")
    void testInvalidToken() {
        assertThat(tokenProvider.validateToken("malformed.jwt.token")).isFalse();
    }
}
