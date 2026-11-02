package com.safepath.kolkata.admin.dto;

import com.safepath.kolkata.report.dto.ReportStatus;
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
@Schema(description = "Admin request to moderate/change report status")
public class UpdateReportStatusRequest {

    @NotNull(message = "New report status is required")
    @Schema(description = "Updated report status", example = "VERIFIED")
    private ReportStatus status;

    @Schema(description = "Administrative note or reason for change", example = "Verified with local police patrol log.")
    private String reason;
}
