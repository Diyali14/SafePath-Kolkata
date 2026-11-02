package com.safepath.kolkata.safety.controller;

import com.safepath.kolkata.common.dto.ApiResponse;
import com.safepath.kolkata.safety.dto.NearbySafetySummaryResponse;
import com.safepath.kolkata.safety.dto.SafetyZoneResponse;
import com.safepath.kolkata.safety.entity.SafetyZoneType;
import com.safepath.kolkata.safety.service.SafetyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/safety")
@RequiredArgsConstructor
@Tag(name = "Safety Information", description = "Safety zones, safe shelters, police stations, and real-time area risk summaries")
public class SafetyController {

    private final SafetyService safetyService;

    @GetMapping("/zones")
    @Operation(summary = "Get all registered safety zones in Kolkata")
    public ResponseEntity<ApiResponse<List<SafetyZoneResponse>>> getAllZones() {
        List<SafetyZoneResponse> zones = safetyService.getAllSafetyZones();
        return ResponseEntity.ok(ApiResponse.ok(zones));
    }

    @GetMapping("/zones/type/{type}")
    @Operation(summary = "Get safety zones filtered by zone type")
    public ResponseEntity<ApiResponse<List<SafetyZoneResponse>>> getZonesByType(
            @PathVariable("type") SafetyZoneType type) {
        List<SafetyZoneResponse> zones = safetyService.getZonesByType(type);
        return ResponseEntity.ok(ApiResponse.ok(zones));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Get nearby safety infrastructure and incidents within radius")
    public ResponseEntity<ApiResponse<NearbySafetySummaryResponse>> getNearbySafety(
            @RequestParam("lat") double latitude,
            @RequestParam("lon") double longitude,
            @RequestParam(value = "radiusMeters", defaultValue = "3000") double radiusMeters) {
        NearbySafetySummaryResponse summary = safetyService.getNearbySafetySummary(latitude, longitude, radiusMeters);
        return ResponseEntity.ok(ApiResponse.ok(summary));
    }
}
