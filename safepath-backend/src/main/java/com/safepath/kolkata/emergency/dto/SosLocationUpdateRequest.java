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
@Schema(description = "SOS live location update request")
public class SosLocationUpdateRequest {

    @NotNull(message = "Updated location coordinates are required")
    @Valid
    @Schema(description = "Latest real-time location coordinate")
    private CoordinatesDto location;
}
