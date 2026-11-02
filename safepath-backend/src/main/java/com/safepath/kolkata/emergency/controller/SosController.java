package com.safepath.kolkata.emergency.controller;

import com.safepath.kolkata.common.dto.ApiResponse;
import com.safepath.kolkata.common.security.SecurityUtils;
import com.safepath.kolkata.emergency.dto.SosLocationUpdateRequest;
import com.safepath.kolkata.emergency.dto.SosResponse;
import com.safepath.kolkata.emergency.dto.SosTriggerRequest;
import com.safepath.kolkata.emergency.service.SosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/emergency/sos")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Emergency SOS", description = "SOS distress triggers, live location tracking, and cancellation")
public class SosController {

    private final SosService sosService;

    @PostMapping
    @Operation(summary = "Trigger an emergency SOS event and dispatch contact alerts")
    public ResponseEntity<ApiResponse<SosResponse>> triggerSos(
            @Valid @RequestBody SosTriggerRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        SosResponse response = sosService.triggerSos(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response, "SOS distress event triggered"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve SOS event status and dispatch records")
    public ResponseEntity<ApiResponse<SosResponse>> getSosEvent(
            @PathVariable("id") UUID sosId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        SosResponse response = sosService.getSosEvent(userId, sosId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel an active SOS event")
    public ResponseEntity<ApiResponse<SosResponse>> cancelSos(
            @PathVariable("id") UUID sosId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        SosResponse response = sosService.cancelSos(userId, sosId);
        return ResponseEntity.ok(ApiResponse.ok(response, "SOS event cancelled"));
    }

    @PostMapping("/{id}/location")
    @Operation(summary = "Stream live location coordinates during an active SOS event")
    public ResponseEntity<ApiResponse<SosResponse>> updateLocation(
            @PathVariable("id") UUID sosId,
            @Valid @RequestBody SosLocationUpdateRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        SosResponse response = sosService.updateLocation(userId, sosId, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "SOS location updated"));
    }
}
