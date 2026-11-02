package com.safepath.kolkata.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Admin operational metrics and system dashboard summary")
public class AdminDashboardResponse {

    @Schema(description = "Total registered user accounts", example = "1250")
    private long totalUsers;

    @Schema(description = "Total submitted community incident reports", example = "342")
    private long totalReports;

    @Schema(description = "Reports awaiting review / submitted", example = "28")
    private long pendingReports;

    @Schema(description = "Community verified safety reports", example = "260")
    private long verifiedReports;

    @Schema(description = "Total SOS distress events triggered", example = "15")
    private long totalSosEvents;

    @Schema(description = "Currently active SOS distress events", example = "1")
    private long activeSosEvents;

    @Schema(description = "Total registered safety zones and safe shelters", example = "45")
    private long totalSafetyZones;
}
