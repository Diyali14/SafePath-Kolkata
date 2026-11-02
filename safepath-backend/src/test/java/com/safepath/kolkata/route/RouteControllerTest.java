package com.safepath.kolkata.route;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.route.dto.RoutePreference;
import com.safepath.kolkata.route.dto.RouteRequest;
import com.safepath.kolkata.route.dto.RouteResponse;
import com.safepath.kolkata.route.dto.RouteRiskLevel;
import com.safepath.kolkata.route.service.RouteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RouteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RouteService routeService;

    @Test
    @DisplayName("POST /api/v1/routes should return route candidates with riskLevel UNAVAILABLE")
    void testComputeRoutesEndpoint() throws Exception {
        RouteRequest request = RouteRequest.builder()
                .source(CoordinatesDto.builder().latitude(22.5726).longitude(88.3639).build())
                .destination(CoordinatesDto.builder().latitude(22.5448).longitude(88.3426).build())
                .preference(RoutePreference.FASTEST)
                .build();

        when(routeService.computeRoutes(any(), any())).thenReturn(List.of(
                RouteResponse.builder()
                        .routeId(UUID.randomUUID())
                        .distanceMeters(5200.0)
                        .durationSeconds(1080)
                        .geometry("encoded_poly")
                        .routeType(RoutePreference.FASTEST)
                        .riskScore(null)
                        .riskLevel(RouteRiskLevel.UNAVAILABLE)
                        .summary("Kolkata Arterial Route")
                        .build()
        ));

        mockMvc.perform(post("/api/v1/routes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].distanceMeters").value(5200.0))
                .andExpect(jsonPath("$.data[0].riskLevel").value("UNAVAILABLE"))
                .andExpect(jsonPath("$.data[0].riskScore").doesNotExist());
    }
}
