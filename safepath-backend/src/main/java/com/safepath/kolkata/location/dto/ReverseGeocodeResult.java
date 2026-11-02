package com.safepath.kolkata.location.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Reverse geocoding address result")
public class ReverseGeocodeResult {

    @Schema(description = "Full formatted address", example = "SSKM Hospital, AJC Bose Road, Bhowanipore, Kolkata, West Bengal, 700020, India")
    private String displayName;

    @Schema(description = "Street or road name", example = "Acharya Jagadish Chandra Bose Road")
    private String road;

    @Schema(description = "Neighbourhood or area", example = "Bhowanipore")
    private String neighbourhood;

    @Schema(description = "Suburb / district", example = "South Kolkata")
    private String suburb;

    @Schema(description = "City", example = "Kolkata")
    private String city;

    @Schema(description = "Postal code", example = "700020")
    private String postcode;

    @Schema(description = "Latitude coordinate", example = "22.5398")
    private Double latitude;

    @Schema(description = "Longitude coordinate", example = "88.3426")
    private Double longitude;
}
