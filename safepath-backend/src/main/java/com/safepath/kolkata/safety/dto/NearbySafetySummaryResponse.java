package com.safepath.kolkata.safety.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Nearby safety infrastructure and incident summary")
public class NearbySafetySummaryResponse {

    @Schema(description = "List of nearby safety zones, police stations, and safe shelters sorted by proximity")
    private List<SafetyZoneResponse> safetyZones;

    @Schema(description = "Count of active safety reports within query radius", example = "3")
    private long nearbyReportsCount;

    @Schema(description = "Overall safety risk assessment for the area (UNAVAILABLE in Phase 1)")
    private RiskScoreDto overallRisk;
}
