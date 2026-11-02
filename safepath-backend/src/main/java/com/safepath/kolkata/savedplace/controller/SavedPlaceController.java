package com.safepath.kolkata.savedplace.controller;

import com.safepath.kolkata.common.dto.ApiResponse;
import com.safepath.kolkata.common.dto.PagedResponse;
import com.safepath.kolkata.common.security.SecurityUtils;
import com.safepath.kolkata.savedplace.dto.SavedPlaceRequest;
import com.safepath.kolkata.savedplace.dto.SavedPlaceResponse;
import com.safepath.kolkata.savedplace.service.SavedPlaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/places/saved")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Saved Places", description = "Personal saved places (Home, Work, College, Frequent destinations)")
public class SavedPlaceController {

    private final SavedPlaceService savedPlaceService;

    @GetMapping
    @Operation(summary = "Get paginated saved places for current user")
    public ResponseEntity<ApiResponse<PagedResponse<SavedPlaceResponse>>> getSavedPlaces(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        UUID userId = SecurityUtils.getCurrentUserId();
        PagedResponse<SavedPlaceResponse> places = savedPlaceService.getSavedPlaces(userId, pageable);
        return ResponseEntity.ok(ApiResponse.ok(places));
    }

    @PostMapping
    @Operation(summary = "Save a new location")
    public ResponseEntity<ApiResponse<SavedPlaceResponse>> createSavedPlace(
            @Valid @RequestBody SavedPlaceRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        SavedPlaceResponse place = savedPlaceService.createSavedPlace(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(place, "Place saved successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a saved location")
    public ResponseEntity<ApiResponse<Void>> deleteSavedPlace(
            @PathVariable("id") UUID placeId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        savedPlaceService.deleteSavedPlace(userId, placeId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Saved place deleted successfully"));
    }
}
