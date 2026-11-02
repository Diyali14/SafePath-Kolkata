package com.safepath.kolkata.report.dto;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Safety community report submission request")
public class CreateReportRequest {

    @NotNull(message = "Category is required")
    @Schema(description = "Report incident category", example = "POOR_LIGHTING")
    private ReportCategory category;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
    @Schema(description = "Detailed incident explanation", example = "Street lights are completely broken along the footpath behind the metro station.")
    private String description;

    @NotNull(message = "Location is required")
    @Valid
    @Schema(description = "Incident coordinates")
    private CoordinatesDto location;

    @NotNull(message = "Incident time is required")
    @PastOrPresent(message = "Incident time cannot be in the future")
    @Schema(description = "Approximate timestamp of incident")
    private Instant incidentTime;

    @Builder.Default
    @Schema(description = "Optional list of uploaded attachment file references")
    private List<String> attachments = new ArrayList<>();
}
