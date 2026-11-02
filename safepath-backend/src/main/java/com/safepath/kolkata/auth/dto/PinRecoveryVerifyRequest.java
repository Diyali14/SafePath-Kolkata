package com.safepath.kolkata.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Verification request to complete PIN recovery")
public class PinRecoveryVerifyRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Schema(description = "User registered email", example = "ananya.kolkata@example.com")
    private String email;

    @NotBlank(message = "Recovery code / OTP is required")
    @Schema(description = "6-digit verification code sent to user", example = "739281")
    private String recoveryCode;
}
