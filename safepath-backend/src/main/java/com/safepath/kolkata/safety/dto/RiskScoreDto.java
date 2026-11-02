package com.safepath.kolkata.safety.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.safepath.kolkata.route.dto.RouteRiskLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)
@Schema(description = "Safety risk evaluation result")
public class RiskScoreDto {

    @Schema(description = "Computed risk score (null when ML is unavailable)", example = "null")
    private Double riskScore;

    @Builder.Default
    @Schema(description = "Risk level classification", example = "UNAVAILABLE")
    private RouteRiskLevel riskLevel = RouteRiskLevel.UNAVAILABLE;

    @Schema(description = "Model confidence score [0.0 - 1.0]", example = "null")
    private Double confidence;

    @Builder.Default
    @Schema(description = "Identified risk factors")
    private List<String> riskFactors = new ArrayList<>();

    @Schema(description = "Safety scoring model version", example = "none")
    private String modelVersion;

    @Builder.Default
    @Schema(description = "Evaluation timestamp in UTC")
    private Instant evaluatedAt = Instant.now();

    public static RiskScoreDto unavailable() {
        return RiskScoreDto.builder()
                .riskScore(null)
                .riskLevel(RouteRiskLevel.UNAVAILABLE)
                .confidence(null)
                .riskFactors(List.of())
                .modelVersion("none")
                .evaluatedAt(Instant.now())
                .build();
    }
}
