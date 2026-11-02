package com.safepath.kolkata.safety.scoring;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.route.dto.RouteRiskLevel;
import com.safepath.kolkata.safety.dto.RiskScoreDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Future integration adapter for external Python FastAPI ML inference service.
 * Configurable via `safepath.safety.scoring.ml.enabled=true`.
 * Automatically falls back to unavailable status if ML service is unreachable.
 */
@Component
@ConditionalOnProperty(name = "safepath.safety.scoring.ml.enabled", havingValue = "true")
public class FastApiSafetyScoringProvider implements SafetyScoringProvider {

    private static final Logger log = LoggerFactory.getLogger(FastApiSafetyScoringProvider.class);

    private final WebClient webClient;
    private final Duration timeout;

    public FastApiSafetyScoringProvider(
            WebClient.Builder webClientBuilder,
            @Value("${safepath.safety.scoring.ml.fastapi-url:http://localhost:8000}") String fastApiUrl,
            @Value("${safepath.safety.scoring.ml.read-timeout-ms:5000}") long readTimeoutMs) {
        this.webClient = webClientBuilder.baseUrl(fastApiUrl).build();
        this.timeout = Duration.ofMillis(readTimeoutMs);
    }

    @Override
    public RiskScoreDto evaluateRoute(CoordinatesDto source, CoordinatesDto destination, List<CoordinatesDto> waypoints) {
        try {
            Map<String, Object> requestPayload = Map.of(
                    "source", source,
                    "destination", destination,
                    "waypoints", waypoints != null ? waypoints : List.of()
            );

            FastApiResponse response = webClient.post()
                    .uri("/api/v1/ml/predict-route-risk")
                    .bodyValue(requestPayload)
                    .retrieve()
                    .bodyToMono(FastApiResponse.class)
                    .timeout(timeout)
                    .block();

            if (response != null) {
                return RiskScoreDto.builder()
                        .riskScore(response.riskScore)
                        .riskLevel(mapRiskLevel(response.riskLevel))
                        .confidence(response.confidence)
                        .riskFactors(response.riskFactors != null ? response.riskFactors : List.of())
                        .modelVersion(response.modelVersion != null ? response.modelVersion : "fastapi-1.0")
                        .evaluatedAt(Instant.now())
                        .build();
            }
        } catch (Exception e) {
            log.warn("FastAPI ML service call failed: {}. Falling back to UNAVAILABLE.", e.getMessage());
        }

        return RiskScoreDto.unavailable();
    }

    @Override
    public RiskScoreDto evaluatePoint(double latitude, double longitude) {
        try {
            Map<String, Object> requestPayload = Map.of(
                    "latitude", latitude,
                    "longitude", longitude
            );

            FastApiResponse response = webClient.post()
                    .uri("/api/v1/ml/predict-point-risk")
                    .bodyValue(requestPayload)
                    .retrieve()
                    .bodyToMono(FastApiResponse.class)
                    .timeout(timeout)
                    .block();

            if (response != null) {
                return RiskScoreDto.builder()
                        .riskScore(response.riskScore)
                        .riskLevel(mapRiskLevel(response.riskLevel))
                        .confidence(response.confidence)
                        .riskFactors(response.riskFactors != null ? response.riskFactors : List.of())
                        .modelVersion(response.modelVersion != null ? response.modelVersion : "fastapi-1.0")
                        .evaluatedAt(Instant.now())
                        .build();
            }
        } catch (Exception e) {
            log.warn("FastAPI ML service call failed for point: {}. Falling back to UNAVAILABLE.", e.getMessage());
        }

        return RiskScoreDto.unavailable();
    }

    private RouteRiskLevel mapRiskLevel(String level) {
        if (level == null) {
            return RouteRiskLevel.UNAVAILABLE;
        }
        try {
            return RouteRiskLevel.valueOf(level.toUpperCase());
        } catch (IllegalArgumentException e) {
            return RouteRiskLevel.UNAVAILABLE;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class FastApiResponse {
        public Double riskScore;
        public String riskLevel;
        public Double confidence;
        public List<String> riskFactors;
        public String modelVersion;
    }
}
