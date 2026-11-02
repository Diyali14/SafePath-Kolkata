package com.safepath.kolkata.auth.dto;

import com.safepath.kolkata.user.dto.UserProfileResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Authentication response containing JWT tokens and user profile")
public class AuthResponse {

    @Schema(description = "JWT access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String accessToken;

    @Schema(description = "Opaque refresh token", example = "3c4a85fa-7f8b-4a5e-8b1e-7b7d603a11de")
    private String refreshToken;

    @Builder.Default
    @Schema(description = "Token type", example = "Bearer")
    private String tokenType = "Bearer";

    @Schema(description = "Access token validity in seconds", example = "900")
    private long expiresIn;

    @Schema(description = "User profile information")
    private UserProfileResponse user;
}
