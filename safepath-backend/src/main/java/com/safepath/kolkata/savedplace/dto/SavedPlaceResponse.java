package com.safepath.kolkata.savedplace.dto;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.savedplace.entity.SavedPlace;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Saved place record response")
public class SavedPlaceResponse {

    @Schema(description = "Unique saved place identifier", example = "9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d")
    private UUID id;

    @Schema(description = "Place name", example = "Home")
    private String name;

    @Schema(description = "Street address", example = "Salt Lake Sector II, Kolkata")
    private String address;

    @Schema(description = "Geographic coordinates")
    private CoordinatesDto location;

    @Schema(description = "Place type classification", example = "HOME")
    private PlaceType placeType;

    @Schema(description = "Creation timestamp")
    private Instant createdAt;

    public static SavedPlaceResponse from(SavedPlace place) {
        return SavedPlaceResponse.builder()
                .id(place.getId())
                .name(place.getName())
                .address(place.getAddress())
                .location(CoordinatesDto.builder()
                        .latitude(GeometryUtil.getLatitude(place.getLocation()))
                        .longitude(GeometryUtil.getLongitude(place.getLocation()))
                        .build())
                .placeType(place.getPlaceType())
                .createdAt(place.getCreatedAt())
                .build();
    }
}
