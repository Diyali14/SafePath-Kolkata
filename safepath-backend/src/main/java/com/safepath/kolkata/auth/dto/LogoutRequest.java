package com.safepath.kolkata.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Logout request")
public class LogoutRequest {

    @NotBlank(message = "Refresh token is required to revoke session")
    @Schema(description = "Current session refresh token", example = "4f8a32a1-...")
    private String refreshToken;
}
