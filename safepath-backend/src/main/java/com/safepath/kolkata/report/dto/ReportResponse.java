package com.safepath.kolkata.report.dto;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.report.entity.Report;
import com.safepath.kolkata.report.entity.ReportAttachment;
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
@Schema(description = "Safety report response (reporter identity redacted for privacy protection)")
public class ReportResponse {

    @Schema(description = "Unique report identifier", example = "9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d")
    private UUID id;

    @Schema(description = "Incident category", example = "POOR_LIGHTING")
    private ReportCategory category;

    @Schema(description = "Incident description")
    private String description;

    @Schema(description = "Incident geographic coordinates")
    private CoordinatesDto location;

    @Schema(description = "Incident timestamp")
    private Instant incidentTime;

    @Schema(description = "Current report status", example = "VERIFIED")
    private ReportStatus status;

    @Builder.Default
    @Schema(description = "List of attachment references")
    private List<String> attachments = new ArrayList<>();

    @Schema(description = "Number of community confirmations", example = "5")
    private long confirmationsCount;

    @Schema(description = "Number of community disputes", example = "0")
    private long disputesCount;

    @Schema(description = "Report submission timestamp")
    private Instant createdAt;

    @Schema(description = "Distance in meters when queried near a location", example = "250.0")
    private Double distanceMeters;

    public static ReportResponse from(Report report) {
        long confirmed = 0;
        long disputed = 0;
        if (report.getVerifications() != null) {
            confirmed = report.getVerifications().stream()
                    .filter(v -> v.getVerificationStatus() == VerificationStatus.CONFIRMED)
                    .count();
            disputed = report.getVerifications().stream()
                    .filter(v -> v.getVerificationStatus() == VerificationStatus.DISPUTED)
                    .count();
        }

        List<String> attachmentRefs = new ArrayList<>();
        if (report.getAttachments() != null) {
            attachmentRefs = report.getAttachments().stream()
                    .map(ReportAttachment::getFileReference)
                    .toList();
        }

        return ReportResponse.builder()
                .id(report.getId())
                .category(report.getCategory())
                .description(report.getDescription())
                .location(CoordinatesDto.builder()
                        .latitude(GeometryUtil.getLatitude(report.getLocation()))
                        .longitude(GeometryUtil.getLongitude(report.getLocation()))
                        .build())
                .incidentTime(report.getIncidentTime())
                .status(report.getStatus())
                .attachments(attachmentRefs)
                .confirmationsCount(confirmed)
                .disputesCount(disputed)
                .createdAt(report.getCreatedAt())
                .build();
    }
}
