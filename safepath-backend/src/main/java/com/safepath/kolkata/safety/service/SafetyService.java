package com.safepath.kolkata.safety.service;

import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.report.repository.ReportRepository;
import com.safepath.kolkata.safety.dto.NearbySafetySummaryResponse;
import com.safepath.kolkata.safety.dto.RiskScoreDto;
import com.safepath.kolkata.safety.dto.SafetyZoneResponse;
import com.safepath.kolkata.safety.entity.SafetyZone;
import com.safepath.kolkata.safety.entity.SafetyZoneType;
import com.safepath.kolkata.safety.repository.SafetyZoneRepository;
import com.safepath.kolkata.safety.scoring.SafetyScoringProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SafetyService {

    private final SafetyZoneRepository safetyZoneRepository;
    private final ReportRepository reportRepository;
    private final SafetyScoringProvider safetyScoringProvider;

    @Transactional(readOnly = true)
    @Cacheable(value = "safety-zones")
    public List<SafetyZoneResponse> getAllSafetyZones() {
        return safetyZoneRepository.findAll().stream()
                .map(SafetyZoneResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SafetyZoneResponse> getZonesByType(SafetyZoneType zoneType) {
        return safetyZoneRepository.findByZoneType(zoneType).stream()
                .map(SafetyZoneResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public NearbySafetySummaryResponse getNearbySafetySummary(double latitude, double longitude, double radiusMeters) {
        GeometryUtil.validateCoordinates(latitude, longitude);
        double boundedRadius = Math.min(Math.max(radiusMeters, 100.0), 20000.0); // 100m to 20km

        List<SafetyZone> zones = safetyZoneRepository.findNearbySafetyZones(latitude, longitude, boundedRadius, 25);
        List<SafetyZoneResponse> zoneResponses = zones.stream()
                .map(z -> {
                    SafetyZoneResponse resp = SafetyZoneResponse.from(z);
                    resp.setDistanceMeters(GeometryUtil.haversineDistanceMeters(
                            latitude, longitude, resp.getLatitude(), resp.getLongitude()));
                    return resp;
                })
                .toList();

        long nearbyReportsCount = reportRepository.countNearbyActiveReports(latitude, longitude, boundedRadius);
        RiskScoreDto overallRisk = safetyScoringProvider.evaluatePoint(latitude, longitude);

        return NearbySafetySummaryResponse.builder()
                .safetyZones(zoneResponses)
                .nearbyReportsCount(nearbyReportsCount)
                .overallRisk(overallRisk)
                .build();
    }
}
