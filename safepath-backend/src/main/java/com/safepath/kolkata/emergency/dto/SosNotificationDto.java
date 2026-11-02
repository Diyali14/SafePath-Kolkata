package com.safepath.kolkata.emergency.dto;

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
@Schema(description = "SOS notification dispatch record")
public class SosNotificationDto {

    @Schema(description = "Notification record identifier")
    private UUID id;

    @Schema(description = "Emergency contact name")
    private String contactName;

    @Schema(description = "Emergency contact phone number")
    private String phoneNumber;

    @Schema(description = "Notification dispatch status")
    private DeliveryStatus deliveryStatus;

    @Schema(description = "External gateway reference ID")
    private String providerReference;

    @Schema(description = "Creation timestamp")
    private Instant createdAt;
}
