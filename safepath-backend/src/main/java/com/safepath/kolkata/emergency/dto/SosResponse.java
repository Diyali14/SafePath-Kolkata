package com.safepath.kolkata.emergency.dto;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.emergency.entity.SosEvent;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "SOS event details and status")
public class SosResponse {

    @Schema(description = "Unique SOS event ID", example = "9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d")
    private UUID id;

    @Schema(description = "Current SOS life cycle status", example = "TRIGGERED")
    private SosStatus status;

    @Schema(description = "Last recorded coordinates")
    private CoordinatesDto location;

    @Schema(description = "Timestamp when SOS was initiated")
    private Instant triggeredAt;

    @Schema(description = "Timestamp when SOS was cancelled by user")
    private Instant cancelledAt;

    @Schema(description = "Timestamp when SOS was resolved")
    private Instant resolvedAt;

    @Builder.Default
    @Schema(description = "Delivery status of alerts to registered emergency contacts")
    private List<SosNotificationDto> notifications = new ArrayList<>();

    public static SosResponse from(SosEvent event) {
        List<SosNotificationDto> notificationDtos = new ArrayList<>();
        if (event.getNotifications() != null) {
            notificationDtos = event.getNotifications().stream()
                    .map(n -> SosNotificationDto.builder()
                            .id(n.getId())
                            .contactName(n.getEmergencyContact() != null ? n.getEmergencyContact().getContactName() : "Unknown")
                            .phoneNumber(n.getEmergencyContact() != null ? n.getEmergencyContact().getPhoneNumber() : "")
                            .deliveryStatus(n.getDeliveryStatus())
                            .providerReference(n.getProviderReference())
                            .createdAt(n.getCreatedAt())
                            .build())
                    .toList();
        }

        return SosResponse.builder()
                .id(event.getId())
                .status(event.getStatus())
                .location(CoordinatesDto.builder()
                        .latitude(GeometryUtil.getLatitude(event.getLocation()))
                        .longitude(GeometryUtil.getLongitude(event.getLocation()))
                        .build())
                .triggeredAt(event.getTriggeredAt())
                .cancelledAt(event.getCancelledAt())
                .resolvedAt(event.getResolvedAt())
                .notifications(notificationDtos)
                .build();
    }
}
