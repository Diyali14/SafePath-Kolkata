package com.safepath.kolkata.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "PIN recovery status and authorization response")
public class PinRecoveryResponse {

    @Schema(description = "Status message", example = "Verification successful. You may now reset your device PIN.")
    private String message;

    @Schema(description = "Single-use authorization reset token to permit PIN overwrite in Android secure storage")
    private String resetAuthorizationToken;

    @Schema(description = "Token expiration timestamp")
    private Instant expiresAt;
}
