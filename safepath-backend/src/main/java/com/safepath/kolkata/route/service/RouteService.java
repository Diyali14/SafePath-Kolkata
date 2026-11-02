package com.safepath.kolkata.route.service;

import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.route.dto.RoutePreference;
import com.safepath.kolkata.route.dto.RouteRequest;
import com.safepath.kolkata.route.dto.RouteResponse;
import com.safepath.kolkata.route.entity.RouteHistory;
import com.safepath.kolkata.route.provider.RouteProvider;
import com.safepath.kolkata.route.repository.RouteHistoryRepository;
import com.safepath.kolkata.safety.dto.RiskScoreDto;
import com.safepath.kolkata.safety.scoring.SafetyScoringProvider;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RouteService {

    private static final Logger log = LoggerFactory.getLogger(RouteService.class);

    private final RouteProvider routeProvider;
    private final SafetyScoringProvider safetyScoringProvider;
    private final RouteHistoryRepository routeHistoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public List<RouteResponse> computeRoutes(RouteRequest request, UUID userId) {
        GeometryUtil.validateCoordinates(request.getSource().getLatitude(), request.getSource().getLongitude());
        GeometryUtil.validateCoordinates(request.getDestination().getLatitude(), request.getDestination().getLongitude());

        RoutePreference pref = request.getPreference() != null ? request.getPreference() : RoutePreference.FASTEST;
        List<RouteResponse> routes = routeProvider.calculateRoutes(request.getSource(), request.getDestination(), pref);

        // Apply safety evaluation (Phase 1 returns UNAVAILABLE)
        for (RouteResponse route : routes) {
            RiskScoreDto risk = safetyScoringProvider.evaluateRoute(request.getSource(), request.getDestination(), List.of());
            route.setRiskScore(risk.getRiskScore());
            route.setRiskLevel(risk.getRiskLevel());
        }

        // Persist to RouteHistory for authenticated user
        if (userId != null && !routes.isEmpty()) {
            try {
                User user = userRepository.findById(userId).orElse(null);
                if (user != null) {
                    RouteResponse primaryRoute = routes.get(0);
                    RouteHistory history = RouteHistory.builder()
                            .user(user)
                            .sourceLocation(GeometryUtil.createPoint(request.getSource().getLatitude(), request.getSource().getLongitude()))
                            .destinationLocation(GeometryUtil.createPoint(request.getDestination().getLatitude(), request.getDestination().getLongitude()))
                            .sourceAddress(request.getSourceAddress())
                            .destinationAddress(request.getDestinationAddress())
                            .distanceMeters(primaryRoute.getDistanceMeters())
                            .durationSeconds(primaryRoute.getDurationSeconds())
                            .selectedRouteType(primaryRoute.getRouteType())
                            .build();

                    routeHistoryRepository.save(history);
                }
            } catch (Exception e) {
                log.warn("Failed to record route history: {}", e.getMessage());
            }
        }

        return routes;
    }
}
