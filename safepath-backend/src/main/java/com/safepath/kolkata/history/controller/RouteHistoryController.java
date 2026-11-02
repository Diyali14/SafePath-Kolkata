package com.safepath.kolkata.history.controller;

import com.safepath.kolkata.common.dto.ApiResponse;
import com.safepath.kolkata.common.dto.PagedResponse;
import com.safepath.kolkata.common.security.SecurityUtils;
import com.safepath.kolkata.history.dto.RouteHistoryResponse;
import com.safepath.kolkata.history.service.RouteHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/routes/history")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Route History", description = "Personal past route queries and navigation history")
public class RouteHistoryController {

    private final RouteHistoryService routeHistoryService;

    @GetMapping
    @Operation(summary = "Get paginated route navigation history for current user")
    public ResponseEntity<ApiResponse<PagedResponse<RouteHistoryResponse>>> getRouteHistory(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        UUID userId = SecurityUtils.getCurrentUserId();
        PagedResponse<RouteHistoryResponse> history = routeHistoryService.getRouteHistory(userId, pageable);
        return ResponseEntity.ok(ApiResponse.ok(history));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get details of a specific route history record")
    public ResponseEntity<ApiResponse<RouteHistoryResponse>> getRouteHistoryById(
            @PathVariable("id") UUID historyId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        RouteHistoryResponse response = routeHistoryService.getRouteHistoryById(userId, historyId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a route history record")
    public ResponseEntity<ApiResponse<Void>> deleteRouteHistory(
            @PathVariable("id") UUID historyId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        routeHistoryService.deleteRouteHistory(userId, historyId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Route history record deleted successfully"));
    }
}
