package com.safepath.kolkata.safety.dto;

import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.safety.entity.SafetyZone;
import com.safepath.kolkata.safety.entity.SafetyZoneType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.Point;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Safety infrastructure zone response")
public class SafetyZoneResponse {

    @Schema(description = "Unique zone identifier", example = "a2c1f938-12d4-46ab-83cb-8c909e39401b")
    private UUID id;

    @Schema(description = "Name of the safety zone / station / hospital", example = "Park Street Police Station")
    private String name;

    @Schema(description = "Type of safety zone", example = "POLICE_STATION")
    private SafetyZoneType zoneType;

    @Schema(description = "Latitude coordinate", example = "22.5512")
    private double latitude;

    @Schema(description = "Longitude coordinate", example = "88.3562")
    private double longitude;

    @Schema(description = "Description of services and facilities", example = "24x7 Active police station with dedicated women assistance cell")
    private String description;

    @Schema(description = "Originating authority / data source", example = "KOLKATA_POLICE")
    private String dataSource;

    @Schema(description = "Proximity distance in meters when queried relative to a coordinate", example = "350.5")
    private Double distanceMeters;

    public static SafetyZoneResponse from(SafetyZone zone) {
        double lat = 0.0;
        double lon = 0.0;
        if (zone.getGeometry() instanceof Point pt) {
            lat = GeometryUtil.getLatitude(pt);
            lon = GeometryUtil.getLongitude(pt);
        } else if (zone.getGeometry() != null) {
            lat = zone.getGeometry().getCentroid().getY();
            lon = zone.getGeometry().getCentroid().getX();
        }

        return SafetyZoneResponse.builder()
                .id(zone.getId())
                .name(zone.getName())
                .zoneType(zone.getZoneType())
                .latitude(lat)
                .longitude(lon)
                .description(zone.getDescription())
                .dataSource(zone.getDataSource())
                .build();
    }
}
