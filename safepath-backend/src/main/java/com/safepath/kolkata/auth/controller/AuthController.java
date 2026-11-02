package com.safepath.kolkata.auth.controller;

import com.safepath.kolkata.auth.dto.AuthResponse;
import com.safepath.kolkata.auth.dto.LoginRequest;
import com.safepath.kolkata.auth.dto.LogoutRequest;
import com.safepath.kolkata.auth.dto.PinRecoveryInitiateRequest;
import com.safepath.kolkata.auth.dto.PinRecoveryResponse;
import com.safepath.kolkata.auth.dto.PinRecoveryVerifyRequest;
import com.safepath.kolkata.auth.dto.RefreshTokenRequest;
import com.safepath.kolkata.auth.dto.RegisterRequest;
import com.safepath.kolkata.auth.service.AuthService;
import com.safepath.kolkata.auth.service.PinRecoveryService;
import com.safepath.kolkata.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User registration, login, token refresh, and PIN recovery endpoints")
public class AuthController {

    private final AuthService authService;
    private final PinRecoveryService pinRecoveryService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user account")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response, "User registered successfully"));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user credentials and obtain JWT tokens")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Authentication successful"));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token using a valid refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Token refreshed successfully"));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout and invalidate current refresh session")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request);
        return ResponseEntity.ok(ApiResponse.ok(null, "Logged out successfully"));
    }

    @PostMapping("/pin-recovery/initiate")
    @Operation(summary = "Initiate verified PIN recovery for local Android app-lock")
    public ResponseEntity<ApiResponse<Void>> initiatePinRecovery(@Valid @RequestBody PinRecoveryInitiateRequest request) {
        pinRecoveryService.initiatePinRecovery(request);
        return ResponseEntity.ok(ApiResponse.ok(null, "PIN recovery code sent to verified email"));
    }

    @PostMapping("/pin-recovery/verify")
    @Operation(summary = "Verify PIN recovery code and acquire single-use reset authorization token")
    public ResponseEntity<ApiResponse<PinRecoveryResponse>> verifyPinRecovery(@Valid @RequestBody PinRecoveryVerifyRequest request) {
        PinRecoveryResponse response = pinRecoveryService.verifyPinRecovery(request);
        return ResponseEntity.ok(ApiResponse.ok(response, "PIN recovery verified"));
    }
}
