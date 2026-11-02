package com.safepath.kolkata.safety.scoring;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.safety.dto.RiskScoreDto;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Default implementation for Phase 1 release when ML service is not deployed.
 * Always returns explicit UNAVAILABLE status rather than fake scores.
 */
@Component
@ConditionalOnProperty(name = "safepath.safety.scoring.ml.enabled", havingValue = "false", matchIfMissing = true)
public class UnavailableSafetyScoringProvider implements SafetyScoringProvider {

    @Override
    public RiskScoreDto evaluateRoute(CoordinatesDto source, CoordinatesDto destination, List<CoordinatesDto> waypoints) {
        return RiskScoreDto.unavailable();
    }

    @Override
    public RiskScoreDto evaluatePoint(double latitude, double longitude) {
        return RiskScoreDto.unavailable();
    }
}
