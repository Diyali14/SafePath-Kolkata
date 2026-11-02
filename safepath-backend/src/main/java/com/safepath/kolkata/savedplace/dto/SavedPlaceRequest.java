package com.safepath.kolkata.savedplace.dto;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to save a personal place")
public class SavedPlaceRequest {

    @NotBlank(message = "Place name is required")
    @Size(min = 2, max = 100, message = "Place name must be between 2 and 100 characters")
    @Schema(description = "Label for the saved place", example = "Home")
    private String name;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    @Schema(description = "Street address or landmark description", example = "Salt Lake Sector II, Kolkata")
    private String address;

    @NotNull(message = "Location coordinates are required")
    @Valid
    @Schema(description = "Coordinates of the saved place")
    private CoordinatesDto location;

    @Builder.Default
    @Schema(description = "Place category", example = "HOME")
    private PlaceType placeType = PlaceType.OTHER;
}
