package com.safepath.kolkata.emergency.dto;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "SOS emergency event trigger request")
public class SosTriggerRequest {

    @NotNull(message = "Location coordinates are required to trigger SOS")
    @Valid
    @Schema(description = "Current geographic coordinates of distress")
    private CoordinatesDto location;

    @Schema(description = "Optional emergency notes or alert message", example = "Help, I feel unsafe and being followed near Shyambazar")
    private String notes;
}
