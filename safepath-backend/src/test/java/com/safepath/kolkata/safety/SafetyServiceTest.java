package com.safepath.kolkata.safety;

import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.report.repository.ReportRepository;
import com.safepath.kolkata.route.dto.RouteRiskLevel;
import com.safepath.kolkata.safety.dto.NearbySafetySummaryResponse;
import com.safepath.kolkata.safety.dto.RiskScoreDto;
import com.safepath.kolkata.safety.dto.SafetyZoneResponse;
import com.safepath.kolkata.safety.entity.SafetyZone;
import com.safepath.kolkata.safety.entity.SafetyZoneType;
import com.safepath.kolkata.safety.repository.SafetyZoneRepository;
import com.safepath.kolkata.safety.scoring.SafetyScoringProvider;
import com.safepath.kolkata.safety.service.SafetyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SafetyServiceTest {

    @Mock
    private SafetyZoneRepository safetyZoneRepository;

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private SafetyScoringProvider safetyScoringProvider;

    private SafetyService safetyService;

    @BeforeEach
    void setUp() {
        safetyService = new SafetyService(safetyZoneRepository, reportRepository, safetyScoringProvider);
    }

    @Test
    @DisplayName("Should retrieve nearby safety summary with calculated distances and Phase 1 unavailable risk score")
    void testGetNearbySafetySummary() {
        double lat = 22.5512;
        double lon = 88.3562;

        SafetyZone zone = SafetyZone.builder()
                .id(UUID.randomUUID())
                .name("Park Street Police Station")
                .zoneType(SafetyZoneType.POLICE_STATION)
                .geometry(GeometryUtil.createPoint(22.5512, 88.3562))
                .description("24x7 Active police station")
                .dataSource("KOLKATA_POLICE")
                .build();

        when(safetyZoneRepository.findNearbySafetyZones(eq(lat), eq(lon), anyDouble(), anyInt()))
                .thenReturn(List.of(zone));
        when(reportRepository.countNearbyActiveReports(eq(lat), eq(lon), anyDouble()))
                .thenReturn(2L);
        when(safetyScoringProvider.evaluatePoint(lat, lon))
                .thenReturn(RiskScoreDto.unavailable());

        NearbySafetySummaryResponse summary = safetyService.getNearbySafetySummary(lat, lon, 3000.0);

        assertThat(summary).isNotNull();
        assertThat(summary.getSafetyZones()).hasSize(1);
        SafetyZoneResponse zResp = summary.getSafetyZones().get(0);
        assertThat(zResp.getName()).isEqualTo("Park Street Police Station");
        assertThat(zResp.getDistanceMeters()).isLessThan(10.0); // essentially 0m
        assertThat(summary.getNearbyReportsCount()).isEqualTo(2L);
        assertThat(summary.getOverallRisk().getRiskLevel()).isEqualTo(RouteRiskLevel.UNAVAILABLE);
    }
}
