package com.safepath.kolkata.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Verification tally result")
public class ReportVerificationResponse {

    @Schema(description = "Report ID")
    private UUID reportId;

    @Schema(description = "Total confirmations")
    private long confirmationsCount;

    @Schema(description = "Total disputes")
    private long disputesCount;

    @Schema(description = "Current report status")
    private ReportStatus currentStatus;
}
