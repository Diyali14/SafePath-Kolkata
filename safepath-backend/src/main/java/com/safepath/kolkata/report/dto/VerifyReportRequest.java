package com.safepath.kolkata.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Community report verification vote")
public class VerifyReportRequest {

    @NotNull(message = "Verification status (CONFIRMED or DISPUTED) is required")
    @Schema(description = "Verification vote", example = "CONFIRMED")
    private VerificationStatus verificationStatus;
}
