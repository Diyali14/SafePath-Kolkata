package com.safepath.kolkata.route.provider;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.route.dto.RoutePreference;
import com.safepath.kolkata.route.dto.RouteResponse;
import com.safepath.kolkata.route.dto.RouteRiskLevel;
import com.safepath.kolkata.route.dto.RouteStepDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Component
public class OsrmRouteProvider implements RouteProvider {

    private static final Logger log = LoggerFactory.getLogger(OsrmRouteProvider.class);

    private final WebClient webClient;
    private final Duration readTimeout;

    public OsrmRouteProvider(
            WebClient.Builder webClientBuilder,
            @Value("${safepath.routing.osrm.base-url:https://router.project-osrm.org}") String baseUrl,
            @Value("${safepath.routing.osrm.read-timeout-ms:8000}") long readTimeoutMs) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.readTimeout = Duration.ofMillis(readTimeoutMs);
    }

    @Override
    @Cacheable(value = "routes", key = "#source.latitude + ',' + #source.longitude + '->' + #destination.latitude + ',' + #destination.longitude + ':' + #preference")
    public List<RouteResponse> calculateRoutes(CoordinatesDto source, CoordinatesDto destination, RoutePreference preference) {
        GeometryUtil.validateCoordinates(source.getLatitude(), source.getLongitude());
        GeometryUtil.validateCoordinates(destination.getLatitude(), destination.getLongitude());

        try {
            // OSRM format: /route/v1/driving/{lon1},{lat1};{lon2},{lat2}?overview=full&geometries=polyline&alternatives=true&steps=true
            String coordinatesPath = String.format(Locale.ROOT, "/route/v1/driving/%.6f,%.6f;%.6f,%.6f",
                    source.getLongitude(), source.getLatitude(),
                    destination.getLongitude(), destination.getLatitude());

            OsrmResponse osrmResponse = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(coordinatesPath)
                            .queryParam("overview", "full")
                            .queryParam("geometries", "polyline")
                            .queryParam("alternatives", "true")
                            .queryParam("steps", "true")
                            .build())
                    .retrieve()
                    .bodyToMono(OsrmResponse.class)
                    .timeout(readTimeout)
                    .block();

            if (osrmResponse != null && "Ok".equalsIgnoreCase(osrmResponse.code) && osrmResponse.routes != null && !osrmResponse.routes.isEmpty()) {
                List<RouteResponse> results = new ArrayList<>();
                for (int i = 0; i < osrmResponse.routes.size(); i++) {
                    OsrmRoute route = osrmResponse.routes.get(i);
                    List<RouteStepDto> steps = new ArrayList<>();

                    if (route.legs != null) {
                        for (OsrmLeg leg : route.legs) {
                            if (leg.steps != null) {
                                for (OsrmStep s : leg.steps) {
                                    String instruction = s.maneuver != null && s.maneuver.type != null
                                            ? s.maneuver.type + (s.maneuver.modifier != null ? " " + s.maneuver.modifier : "")
                                            : "Proceed";
                                    steps.add(RouteStepDto.builder()
                                            .instruction(instruction)
                                            .distanceMeters(s.distance)
                                            .durationSeconds(Math.round(s.duration))
                                            .name(s.name != null ? s.name : "Unnamed Road")
                                            .build());
                                }
                            }
                        }
                    }

                    RoutePreference candidateType = (i == 0) ? preference : (i == 1 ? RoutePreference.SHORTEST : RoutePreference.SAFEST);

                    results.add(RouteResponse.builder()
                            .routeId(UUID.randomUUID())
                            .distanceMeters(Math.round(route.distance * 100.0) / 100.0)
                            .durationSeconds(Math.round(route.duration))
                            .geometry(route.geometry != null ? route.geometry : encodeFallbackPolyline(source, destination))
                            .steps(steps)
                            .routeType(candidateType)
                            .riskScore(null)
                            .riskLevel(RouteRiskLevel.UNAVAILABLE)
                            .summary(route.legs != null && !route.legs.isEmpty() && route.legs.get(0).summary != null
                                    ? route.legs.get(0).summary : "Kolkata Arterial Route")
                            .build());
                }
                return results;
            }
        } catch (Exception e) {
            log.warn("OSRM routing service call failed or timed out: {}. Using algorithmic Kolkata fallback route calculation.", e.getMessage());
        }

        return List.of(generateFallbackRoute(source, destination, preference));
    }

    private RouteResponse generateFallbackRoute(CoordinatesDto source, CoordinatesDto destination, RoutePreference preference) {
        double straightDistance = GeometryUtil.haversineDistanceMeters(
                source.getLatitude(), source.getLongitude(),
                destination.getLatitude(), destination.getLongitude());

        // Kolkata urban road circuity factor approx 1.35
        double estimatedDistanceMeters = Math.round(straightDistance * 1.35);

        // Average city speed: ~22 km/h (6.11 m/s)
        long estimatedDurationSeconds = Math.max(60, Math.round(estimatedDistanceMeters / 6.11));

        List<RouteStepDto> steps = new ArrayList<>();
        steps.add(RouteStepDto.builder()
                .instruction("Depart from origin towards nearest main arterial road")
                .distanceMeters(Math.round(estimatedDistanceMeters * 0.2))
                .durationSeconds(Math.round(estimatedDurationSeconds * 0.2))
                .name("Origin Access Road")
                .build());
        steps.add(RouteStepDto.builder()
                .instruction("Continue straight along main Kolkata connecting thoroughfare")
                .distanceMeters(Math.round(estimatedDistanceMeters * 0.6))
                .durationSeconds(Math.round(estimatedDurationSeconds * 0.6))
                .name("Major City Corridor")
                .build());
        steps.add(RouteStepDto.builder()
                .instruction("Turn towards destination approach")
                .distanceMeters(Math.round(estimatedDistanceMeters * 0.2))
                .durationSeconds(Math.round(estimatedDurationSeconds * 0.2))
                .name("Destination Access")
                .build());

        return RouteResponse.builder()
                .routeId(UUID.randomUUID())
                .distanceMeters(estimatedDistanceMeters)
                .durationSeconds(estimatedDurationSeconds)
                .geometry(encodeFallbackPolyline(source, destination))
                .steps(steps)
                .routeType(preference)
                .riskScore(null)
                .riskLevel(RouteRiskLevel.UNAVAILABLE)
                .summary("Main City Corridor (Algorithmic Estimation)")
                .build();
    }

    private String encodeFallbackPolyline(CoordinatesDto source, CoordinatesDto destination) {
        // Simple 2-point polyline encoding
        return encodePolyline(List.of(
                new double[]{source.getLatitude(), source.getLongitude()},
                new double[]{destination.getLatitude(), destination.getLongitude()}
        ));
    }

    private String encodePolyline(List<double[]> points) {
        StringBuilder result = new StringBuilder();
        long prevLat = 0;
        long prevLon = 0;

        for (double[] point : points) {
            long lat = Math.round(point[0] * 1e5);
            long lon = Math.round(point[1] * 1e5);

            encodeValue(lat - prevLat, result);
            encodeValue(lon - prevLon, result);

            prevLat = lat;
            prevLon = lon;
        }

        return result.toString();
    }

    private void encodeValue(long value, StringBuilder result) {
        value = value < 0 ? ~(value << 1) : (value << 1);
        while (value >= 0x20) {
            result.append((char) ((0x20 | (value & 0x1f)) + 63));
            value >>= 5;
        }
        result.append((char) (value + 63));
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class OsrmResponse {
        public String code;
        public List<OsrmRoute> routes;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class OsrmRoute {
        public double distance;
        public double duration;
        public String geometry;
        public List<OsrmLeg> legs;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class OsrmLeg {
        public double distance;
        public double duration;
        public String summary;
        public List<OsrmStep> steps;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class OsrmStep {
        public double distance;
        public double duration;
        public String name;
        public OsrmManeuver maneuver;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class OsrmManeuver {
        public String type;
        public String modifier;
    }
}
