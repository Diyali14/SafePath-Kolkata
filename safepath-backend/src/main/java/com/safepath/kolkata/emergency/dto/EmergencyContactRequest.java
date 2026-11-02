package com.safepath.kolkata.emergency.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Emergency contact registration request")
public class EmergencyContactRequest {

    @NotBlank(message = "Contact name is required")
    @Size(min = 2, max = 100, message = "Contact name must be between 2 and 100 characters")
    @Schema(description = "Full name of emergency contact", example = "Sujata Mukherjee")
    private String contactName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^(\\+91)?[6-9]\\d{9}$", message = "Phone must be a valid 10-digit Indian phone number")
    @Schema(description = "Contact mobile number", example = "+919830888777")
    private String phoneNumber;

    @Size(max = 50, message = "Relationship description must not exceed 50 characters")
    @Schema(description = "Relationship to user", example = "Mother")
    private String relationship;

    @Schema(description = "Whether this is the primary emergency contact", example = "true")
    private boolean isPrimary;
}
