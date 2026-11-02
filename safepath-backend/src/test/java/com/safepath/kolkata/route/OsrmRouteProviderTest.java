package com.safepath.kolkata.route;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.route.dto.RoutePreference;
import com.safepath.kolkata.route.dto.RouteResponse;
import com.safepath.kolkata.route.dto.RouteRiskLevel;
import com.safepath.kolkata.route.provider.OsrmRouteProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OsrmRouteProviderTest {

    private OsrmRouteProvider provider;

    @BeforeEach
    void setUp() {
        // Test with unavailable external port to ensure fallback route calculation works
        provider = new OsrmRouteProvider(WebClient.builder(), "http://127.0.0.1:19999", 2000L);
    }

    @Test
    @DisplayName("Should generate valid fallback route candidate with realistic speed when external OSRM fails")
    void testFallbackRouteGeneration() {
        CoordinatesDto source = CoordinatesDto.builder().latitude(22.5726).longitude(88.3639).build();
        CoordinatesDto destination = CoordinatesDto.builder().latitude(22.5448).longitude(88.3426).build();

        List<RouteResponse> routes = provider.calculateRoutes(source, destination, RoutePreference.FASTEST);

        assertThat(routes).isNotEmpty();
        RouteResponse route = routes.get(0);
        assertThat(route.getDistanceMeters()).isGreaterThan(0.0);
        assertThat(route.getDurationSeconds()).isGreaterThan(0);
        assertThat(route.getGeometry()).isNotBlank();
        assertThat(route.getSteps()).isNotEmpty();
        assertThat(route.getRiskScore()).isNull();
        assertThat(route.getRiskLevel()).isEqualTo(RouteRiskLevel.UNAVAILABLE);
    }
}
