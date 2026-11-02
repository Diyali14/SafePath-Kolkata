package com.safepath.kolkata.route.dto;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Route calculation request")
public class RouteRequest {

    @NotNull(message = "Source location is required")
    @Valid
    @Schema(description = "Origin coordinates")
    private CoordinatesDto source;

    @NotNull(message = "Destination location is required")
    @Valid
    @Schema(description = "Destination coordinates")
    private CoordinatesDto destination;

    @Builder.Default
    @Schema(description = "Route preference (FASTEST, SAFEST, SHORTEST)", example = "FASTEST")
    private RoutePreference preference = RoutePreference.FASTEST;

    @Schema(description = "Optional text description or address of origin", example = "Park Street, Kolkata")
    private String sourceAddress;

    @Schema(description = "Optional text description or address of destination", example = "SSKM Hospital, Kolkata")
    private String destinationAddress;
}
