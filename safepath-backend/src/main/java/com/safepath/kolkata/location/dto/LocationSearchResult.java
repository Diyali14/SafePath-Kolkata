package com.safepath.kolkata.location.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Location search candidate result")
public class LocationSearchResult {

    @Schema(description = "Full formatted address / display name", example = "Park Street, Kolkata, West Bengal, 700016, India")
    private String displayName;

    @Schema(description = "Latitude coordinate", example = "22.5512")
    private Double latitude;

    @Schema(description = "Longitude coordinate", example = "88.3562")
    private Double longitude;

    @Schema(description = "Provider place identifier", example = "osm-1029384")
    private String placeId;

    @Schema(description = "Category or type of place", example = "highway/primary")
    private String type;
}
