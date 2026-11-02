package com.safepath.kolkata.safety.scoring;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.safety.dto.RiskScoreDto;

import java.util.List;

public interface SafetyScoringProvider {

    RiskScoreDto evaluateRoute(CoordinatesDto source, CoordinatesDto destination, List<CoordinatesDto> waypoints);

    RiskScoreDto evaluatePoint(double latitude, double longitude);
}
