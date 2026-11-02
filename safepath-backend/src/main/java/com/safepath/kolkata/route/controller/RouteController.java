package com.safepath.kolkata.route.controller;

import com.safepath.kolkata.common.dto.ApiResponse;
import com.safepath.kolkata.common.security.SecurityUtils;
import com.safepath.kolkata.route.dto.RouteRequest;
import com.safepath.kolkata.route.dto.RouteResponse;
import com.safepath.kolkata.route.service.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/routes")
@RequiredArgsConstructor
@Tag(name = "Routing & Navigation", description = "Calculate optimal and safe routes between coordinates")
public class RouteController {

    private final RouteService routeService;

    @PostMapping
    @Operation(summary = "Calculate route candidates between source and destination")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<List<RouteResponse>>> calculateRoutes(
            @Valid @RequestBody RouteRequest request) {
        UUID userId = null;
        try {
            userId = SecurityUtils.getCurrentUserId();
        } catch (Exception ignored) {
            // Permit anonymous route lookup if user is navigating without logging in
        }

        List<RouteResponse> routes = routeService.computeRoutes(request, userId);
        return ResponseEntity.ok(ApiResponse.ok(routes, "Routes calculated successfully"));
    }
}
