package com.safepath.kolkata.safety;

import com.safepath.kolkata.route.dto.RouteRiskLevel;
import com.safepath.kolkata.safety.dto.NearbySafetySummaryResponse;
import com.safepath.kolkata.safety.dto.RiskScoreDto;
import com.safepath.kolkata.safety.dto.SafetyZoneResponse;
import com.safepath.kolkata.safety.entity.SafetyZoneType;
import com.safepath.kolkata.safety.service.SafetyService;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SafetyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SafetyService safetyService;

    @Test
    @DisplayName("GET /api/v1/safety/zones should return public safety infrastructure zones")
    void testGetSafetyZones() throws Exception {
        when(safetyService.getAllSafetyZones()).thenReturn(List.of(
                SafetyZoneResponse.builder()
                        .id(UUID.randomUUID())
                        .name("Park Street Police Station")
                        .zoneType(SafetyZoneType.POLICE_STATION)
                        .latitude(22.5512)
                        .longitude(88.3562)
                        .dataSource("KOLKATA_POLICE")
                        .build()
        ));

        mockMvc.perform(get("/api/v1/safety/zones")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("Park Street Police Station"))
                .andExpect(jsonPath("$.data[0].zoneType").value("POLICE_STATION"));
    }

    @Test
    @DisplayName("GET /api/v1/safety/nearby should return nearby summary with UNAVAILABLE risk level")
    void testGetNearbySafety() throws Exception {
        when(safetyService.getNearbySafetySummary(22.5512, 88.3562, 3000.0)).thenReturn(
                NearbySafetySummaryResponse.builder()
                        .safetyZones(List.of())
                        .nearbyReportsCount(1L)
                        .overallRisk(RiskScoreDto.unavailable())
                        .build()
        );

        mockMvc.perform(get("/api/v1/safety/nearby")
                        .param("lat", "22.5512")
                        .param("lon", "88.3562")
                        .param("radiusMeters", "3000")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nearbyReportsCount").value(1))
                .andExpect(jsonPath("$.data.overallRisk.riskLevel").value(RouteRiskLevel.UNAVAILABLE.name()));
    }
}
