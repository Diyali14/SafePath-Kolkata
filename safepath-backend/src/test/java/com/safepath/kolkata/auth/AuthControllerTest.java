package com.safepath.kolkata.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safepath.kolkata.auth.dto.*;
import com.safepath.kolkata.auth.service.AuthService;
import com.safepath.kolkata.auth.service.PinRecoveryService;
import com.safepath.kolkata.common.security.CustomUserDetailsService;
import com.safepath.kolkata.common.security.JwtAuthenticationFilter;
import com.safepath.kolkata.common.security.JwtTokenProvider;
import com.safepath.kolkata.user.dto.UserProfileResponse;
import com.safepath.kolkata.user.entity.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private PinRecoveryService pinRecoveryService;

    @Test
    @DisplayName("POST /api/v1/auth/register should return 201 with auth tokens on valid request")
    void testRegisterEndpointSuccess() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Ananya Mukherjee")
                .email("ananya.mukherjee@safepath.org")
                .phone("+919830123456")
                .password("SafePass@2026")
                .build();

        AuthResponse mockResponse = AuthResponse.builder()
                .accessToken("mock-jwt-token")
                .refreshToken("mock-refresh-token")
                .tokenType("Bearer")
                .expiresIn(900L)
                .user(UserProfileResponse.builder()
                        .id(UUID.randomUUID())
                        .fullName("Ananya Mukherjee")
                        .email("ananya.mukherjee@safepath.org")
                        .phone("+919830123456")
                        .role(UserRole.USER)
                        .createdAt(Instant.now())
                        .updatedAt(Instant.now())
                        .build())
                .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.accessToken").value("mock-jwt-token"))
                .andExpect(jsonPath("$.data.user.email").value("ananya.mukherjee@safepath.org"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/register should return 400 when validation fails on weak password")
    void testRegisterWeakPassword() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Ananya Mukherjee")
                .email("ananya.mukherjee@safepath.org")
                .phone("+919830123456")
                .password("weak")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details").isNotEmpty());
    }

    @Test
    @DisplayName("POST /api/v1/auth/login should return 200 with tokens")
    void testLoginEndpointSuccess() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("ananya.mukherjee@safepath.org")
                .password("SafePass@2026")
                .build();

        AuthResponse mockResponse = AuthResponse.builder()
                .accessToken("mock-access-token")
                .refreshToken("mock-refresh-token")
                .tokenType("Bearer")
                .expiresIn(900L)
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("mock-access-token"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/pin-recovery/verify should return 200 with single-use reset authorization token")
    void testPinRecoveryVerifyEndpoint() throws Exception {
        PinRecoveryVerifyRequest request = PinRecoveryVerifyRequest.builder()
                .email("ananya.mukherjee@safepath.org")
                .recoveryCode("748392")
                .build();

        when(pinRecoveryService.verifyPinRecovery(any(PinRecoveryVerifyRequest.class)))
                .thenReturn(PinRecoveryResponse.builder()
                        .message("Verification successful.")
                        .resetAuthorizationToken("auth-token-12345")
                        .expiresAt(Instant.now().plusSeconds(300))
                        .build());

        mockMvc.perform(post("/api/v1/auth/pin-recovery/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.resetAuthorizationToken").value("auth-token-12345"));
    }
}
