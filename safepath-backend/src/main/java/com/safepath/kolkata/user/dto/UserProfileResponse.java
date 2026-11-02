package com.safepath.kolkata.user.dto;

import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User profile response")
public class UserProfileResponse {

    @Schema(description = "Unique user identifier", example = "9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d")
    private UUID id;

    @Schema(description = "Full name", example = "Ananya Mukherjee")
    private String fullName;

    @Schema(description = "Email address", example = "ananya.kolkata@example.com")
    private String email;

    @Schema(description = "Phone number", example = "+919830123456")
    private String phone;

    @Schema(description = "User role", example = "USER")
    private UserRole role;

    @Schema(description = "Account created timestamp", example = "2026-11-02T10:00:00Z")
    private Instant createdAt;

    @Schema(description = "Account last updated timestamp", example = "2026-11-02T10:00:00Z")
    private Instant updatedAt;

    public static UserProfileResponse from(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
