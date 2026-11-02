package com.safepath.kolkata.emergency.dto;

import com.safepath.kolkata.emergency.entity.EmergencyContact;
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
@Schema(description = "Emergency contact response")
public class EmergencyContactResponse {

    @Schema(description = "Contact identifier", example = "9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d")
    private UUID id;

    @Schema(description = "Contact name", example = "Sujata Mukherjee")
    private String contactName;

    @Schema(description = "Contact phone number", example = "+919830888777")
    private String phoneNumber;

    @Schema(description = "Relationship", example = "Mother")
    private String relationship;

    @Schema(description = "Is primary contact", example = "true")
    private boolean isPrimary;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    public static EmergencyContactResponse from(EmergencyContact contact) {
        return EmergencyContactResponse.builder()
                .id(contact.getId())
                .contactName(contact.getContactName())
                .phoneNumber(contact.getPhoneNumber())
                .relationship(contact.getRelationship())
                .isPrimary(contact.isPrimary())
                .createdAt(contact.getCreatedAt())
                .build();
    }
}
