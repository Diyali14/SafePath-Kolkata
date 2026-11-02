package com.safepath.kolkata.user.controller;

import com.safepath.kolkata.common.dto.ApiResponse;
import com.safepath.kolkata.common.security.SecurityUtils;
import com.safepath.kolkata.user.dto.UpdateUserRequest;
import com.safepath.kolkata.user.dto.UserPreferenceDto;
import com.safepath.kolkata.user.dto.UserProfileResponse;
import com.safepath.kolkata.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "User Management", description = "Current authenticated user profile and preference operations")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile() {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        UserProfileResponse response = userService.getCurrentUserProfile(currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile information")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(@Valid @RequestBody UpdateUserRequest request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        UserProfileResponse response = userService.updateCurrentUserProfile(currentUserId, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Profile updated successfully"));
    }

    @DeleteMapping("/me")
    @Operation(summary = "Delete current user account and associated personal records")
    public ResponseEntity<ApiResponse<Void>> deleteAccount() {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        userService.deleteCurrentUser(currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Account deleted successfully"));
    }

    @GetMapping("/me/preferences")
    @Operation(summary = "Get current user preferences")
    public ResponseEntity<ApiResponse<List<UserPreferenceDto>>> getPreferences() {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        List<UserPreferenceDto> preferences = userService.getPreferences(currentUserId);
        return ResponseEntity.ok(ApiResponse.ok(preferences));
    }

    @PutMapping("/me/preferences")
    @Operation(summary = "Set or update a user preference key-value pair")
    public ResponseEntity<ApiResponse<UserPreferenceDto>> setPreference(@Valid @RequestBody UserPreferenceDto dto) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        UserPreferenceDto result = userService.setPreference(currentUserId, dto);
        return ResponseEntity.ok(ApiResponse.ok(result, "Preference updated"));
    }
}
