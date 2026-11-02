package com.safepath.kolkata.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.common.dto.PagedResponse;
import com.safepath.kolkata.report.dto.ReportCategory;
import com.safepath.kolkata.report.dto.ReportResponse;
import com.safepath.kolkata.report.dto.ReportStatus;
import com.safepath.kolkata.report.service.ReportService;
import com.safepath.kolkata.report.storage.AttachmentStorageProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportService reportService;

    @MockBean
    private AttachmentStorageProvider storageProvider;

    @Test
    @DisplayName("GET /api/v1/reports should return public reports without revealing user personal information")
    void testGetReportsEndpoint() throws Exception {
        ReportResponse report = ReportResponse.builder()
                .id(UUID.randomUUID())
                .category(ReportCategory.POOR_LIGHTING)
                .description("Dim corridor")
                .location(CoordinatesDto.builder().latitude(22.5726).longitude(88.3639).build())
                .incidentTime(Instant.now())
                .status(ReportStatus.VERIFIED)
                .confirmationsCount(4)
                .disputesCount(0)
                .build();

        when(reportService.getReports(eq(null), any(Pageable.class)))
                .thenReturn(PagedResponse.<ReportResponse>builder()
                        .content(List.of(report))
                        .page(0)
                        .size(20)
                        .totalElements(1)
                        .totalPages(1)
                        .last(true)
                        .build());

        mockMvc.perform(get("/api/v1/reports")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].category").value("POOR_LIGHTING"))
                .andExpect(jsonPath("$.data.content[0].confirmationsCount").value(4))
                .andExpect(jsonPath("$.data.content[0].user").doesNotExist())
                .andExpect(jsonPath("$.data.content[0].email").doesNotExist())
                .andExpect(jsonPath("$.data.content[0].phone").doesNotExist());
    }

    @Test
    @DisplayName("GET /api/v1/reports/nearby should return reports within radius")
    void testGetNearbyReports() throws Exception {
        ReportResponse report = ReportResponse.builder()
                .id(UUID.randomUUID())
                .category(ReportCategory.ISOLATED_AREA)
                .description("Deserted alleyway")
                .location(CoordinatesDto.builder().latitude(22.5512).longitude(88.3562).build())
                .incidentTime(Instant.now())
                .status(ReportStatus.SUBMITTED)
                .distanceMeters(120.0)
                .build();

        when(reportService.getNearbyReports(22.5512, 88.3562, 3000.0, 25))
                .thenReturn(List.of(report));

        mockMvc.perform(get("/api/v1/reports/nearby")
                        .param("lat", "22.5512")
                        .param("lon", "88.3562")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].category").value("ISOLATED_AREA"))
                .andExpect(jsonPath("$.data[0].distanceMeters").value(120.0));
    }
}
