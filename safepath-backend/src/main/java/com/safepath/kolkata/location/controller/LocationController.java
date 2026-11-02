package com.safepath.kolkata.location.controller;

import com.safepath.kolkata.common.dto.ApiResponse;
import com.safepath.kolkata.location.dto.LocationSearchResult;
import com.safepath.kolkata.location.dto.ReverseGeocodeResult;
import com.safepath.kolkata.location.service.LocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
@Tag(name = "Location & Geocoding", description = "Place search and reverse geocoding services")
public class LocationController {

    private final LocationService locationService;

    @GetMapping("/search")
    @Operation(summary = "Search places by text query")
    public ResponseEntity<ApiResponse<List<LocationSearchResult>>> search(
            @RequestParam("q") String query) {
        List<LocationSearchResult> results = locationService.search(query);
        return ResponseEntity.ok(ApiResponse.ok(results));
    }

    @GetMapping("/reverse-geocode")
    @Operation(summary = "Reverse geocode latitude and longitude to street address")
    public ResponseEntity<ApiResponse<ReverseGeocodeResult>> reverseGeocode(
            @RequestParam("lat") double latitude,
            @RequestParam("lon") double longitude) {
        ReverseGeocodeResult result = locationService.reverseGeocode(latitude, longitude);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
