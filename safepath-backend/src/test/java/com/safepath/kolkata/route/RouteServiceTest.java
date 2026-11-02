package com.safepath.kolkata.route;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.route.dto.RoutePreference;
import com.safepath.kolkata.route.dto.RouteRequest;
import com.safepath.kolkata.route.dto.RouteResponse;
import com.safepath.kolkata.route.dto.RouteRiskLevel;
import com.safepath.kolkata.route.provider.RouteProvider;
import com.safepath.kolkata.route.repository.RouteHistoryRepository;
import com.safepath.kolkata.route.service.RouteService;
import com.safepath.kolkata.safety.dto.RiskScoreDto;
import com.safepath.kolkata.safety.scoring.SafetyScoringProvider;
import com.safepath.kolkata.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouteServiceTest {

    @Mock
    private RouteProvider routeProvider;

    @Mock
    private SafetyScoringProvider safetyScoringProvider;

    @Mock
    private RouteHistoryRepository routeHistoryRepository;

    @Mock
    private UserRepository userRepository;

    private RouteService routeService;

    @BeforeEach
    void setUp() {
        routeService = new RouteService(routeProvider, safetyScoringProvider, routeHistoryRepository, userRepository);
    }

    @Test
    @DisplayName("Should compute route candidates and tag with explicit UNAVAILABLE risk score in Phase 1")
    void testComputeRoutesPhase1() {
        CoordinatesDto source = CoordinatesDto.builder().latitude(22.5726).longitude(88.3639).build();
        CoordinatesDto destination = CoordinatesDto.builder().latitude(22.5448).longitude(88.3426).build();

        RouteRequest request = RouteRequest.builder()
                .source(source)
                .destination(destination)
                .preference(RoutePreference.FASTEST)
                .build();

        when(routeProvider.calculateRoutes(source, destination, RoutePreference.FASTEST))
                .thenReturn(List.of(
                        RouteResponse.builder()
                                .routeId(UUID.randomUUID())
                                .distanceMeters(5200.0)
                                .durationSeconds(1080)
                                .geometry("encoded_poly")
                                .routeType(RoutePreference.FASTEST)
                                .build()
                ));

        when(safetyScoringProvider.evaluateRoute(any(), any(), any()))
                .thenReturn(RiskScoreDto.unavailable());

        List<RouteResponse> routes = routeService.computeRoutes(request, null);

        assertThat(routes).hasSize(1);
        RouteResponse route = routes.get(0);
        assertThat(route.getDistanceMeters()).isEqualTo(5200.0);
        assertThat(route.getDurationSeconds()).isEqualTo(1080);
        assertThat(route.getRiskScore()).isNull();
        assertThat(route.getRiskLevel()).isEqualTo(RouteRiskLevel.UNAVAILABLE);
    }
}
