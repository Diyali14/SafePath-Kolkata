package com.safepath.kolkata.route.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Turn-by-turn navigation step")
public class RouteStepDto {

    @Schema(description = "Maneuver instruction", example = "Turn left onto Park Street")
    private String instruction;

    @Schema(description = "Step distance in meters", example = "450.0")
    private double distanceMeters;

    @Schema(description = "Estimated duration in seconds", example = "65")
    private long durationSeconds;

    @Schema(description = "Street or road name", example = "Park Street")
    private String name;
}
