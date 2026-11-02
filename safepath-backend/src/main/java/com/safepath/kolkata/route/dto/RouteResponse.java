package com.safepath.kolkata.route.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)
@Schema(description = "Calculated route candidate response")
public class RouteResponse {

    @Schema(description = "Unique identifier of generated route candidate", example = "9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d")
    private UUID routeId;

    @Schema(description = "Total route distance in meters", example = "5200.0")
    private double distanceMeters;

    @Schema(description = "Estimated travel duration in seconds", example = "1080")
    private long durationSeconds;

    @Schema(description = "Encoded polyline representing route geometry", example = "g`unCw{shM_@wA?s@...")
    private String geometry;

    @Builder.Default
    @Schema(description = "Turn-by-turn route navigation steps")
    private List<RouteStepDto> steps = new ArrayList<>();

    @Schema(description = "Route preference type", example = "FASTEST")
    private RoutePreference routeType;

    @Schema(description = "Risk assessment score (null in Phase 1 before ML integration)", example = "null")
    private Double riskScore;

    @Builder.Default
    @Schema(description = "Risk level evaluation (defaults to UNAVAILABLE in Phase 1)", example = "UNAVAILABLE")
    private RouteRiskLevel riskLevel = RouteRiskLevel.UNAVAILABLE;

    @Schema(description = "Route summary or main thoroughfare", example = "via Acharya Jagadish Chandra Bose Road")
    private String summary;
}
