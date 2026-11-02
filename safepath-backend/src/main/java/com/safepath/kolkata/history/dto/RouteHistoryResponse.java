package com.safepath.kolkata.history.dto;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.route.dto.RoutePreference;
import com.safepath.kolkata.route.entity.RouteHistory;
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
@Schema(description = "Route history navigation record")
public class RouteHistoryResponse {

    @Schema(description = "Unique history record identifier", example = "9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d")
    private UUID id;

    @Schema(description = "Origin coordinates")
    private CoordinatesDto source;

    @Schema(description = "Destination coordinates")
    private CoordinatesDto destination;

    @Schema(description = "Origin street address / place name", example = "Park Street, Kolkata")
    private String sourceAddress;

    @Schema(description = "Destination street address / place name", example = "SSKM Hospital, Kolkata")
    private String destinationAddress;

    @Schema(description = "Traversed distance in meters", example = "5200.0")
    private double distanceMeters;

    @Schema(description = "Duration in seconds", example = "1080")
    private long durationSeconds;

    @Schema(description = "Selected route preference type", example = "FASTEST")
    private RoutePreference selectedRouteType;

    @Schema(description = "Navigation trip timestamp")
    private Instant createdAt;

    public static RouteHistoryResponse from(RouteHistory history) {
        return RouteHistoryResponse.builder()
                .id(history.getId())
                .source(CoordinatesDto.builder()
                        .latitude(GeometryUtil.getLatitude(history.getSourceLocation()))
                        .longitude(GeometryUtil.getLongitude(history.getSourceLocation()))
                        .build())
                .destination(CoordinatesDto.builder()
                        .latitude(GeometryUtil.getLatitude(history.getDestinationLocation()))
                        .longitude(GeometryUtil.getLongitude(history.getDestinationLocation()))
                        .build())
                .sourceAddress(history.getSourceAddress())
                .destinationAddress(history.getDestinationAddress())
                .distanceMeters(history.getDistanceMeters())
                .durationSeconds(history.getDurationSeconds())
                .selectedRouteType(history.getSelectedRouteType())
                .createdAt(history.getCreatedAt())
                .build();
    }
}
