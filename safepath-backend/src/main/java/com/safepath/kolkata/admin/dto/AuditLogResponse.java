package com.safepath.kolkata.admin.dto;

import com.safepath.kolkata.admin.entity.AdminAuditLog;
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
@Schema(description = "Admin audit log record")
public class AuditLogResponse {

    @Schema(description = "Audit log identifier")
    private UUID id;

    @Schema(description = "Admin user ID")
    private UUID adminUserId;

    @Schema(description = "Admin email")
    private String adminEmail;

    @Schema(description = "Action performed", example = "UPDATE_REPORT_STATUS")
    private String action;

    @Schema(description = "Entity type", example = "REPORT")
    private String entityType;

    @Schema(description = "Target entity ID")
    private String entityId;

    @Schema(description = "Action details")
    private String details;

    @Schema(description = "Source IP address")
    private String ipAddress;

    @Schema(description = "Action timestamp")
    private Instant createdAt;

    public static AuditLogResponse from(AdminAuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .adminUserId(log.getAdminUser() != null ? log.getAdminUser().getId() : null)
                .adminEmail(log.getAdminUser() != null ? log.getAdminUser().getEmail() : null)
                .action(log.getAction())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .details(log.getDetails())
                .ipAddress(log.getIpAddress())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
