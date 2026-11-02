package com.safepath.kolkata.report.controller;

import com.safepath.kolkata.common.dto.ApiResponse;
import com.safepath.kolkata.common.dto.PagedResponse;
import com.safepath.kolkata.common.security.SecurityUtils;
import com.safepath.kolkata.report.dto.*;
import com.safepath.kolkata.report.service.ReportService;
import com.safepath.kolkata.report.storage.AttachmentStorageProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Community Reports", description = "Community-driven safety incident reporting, verification, and spatial alerts")
public class ReportController {

    private final ReportService reportService;
    private final AttachmentStorageProvider storageProvider;

    @PostMapping
    @Operation(summary = "Submit a new safety report (authenticated)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<ReportResponse>> submitReport(
            @Valid @RequestBody CreateReportRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        ReportResponse response = reportService.createReport(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response, "Report submitted successfully"));
    }

    @GetMapping
    @Operation(summary = "Get paginated list of safety reports (public)")
    public ResponseEntity<ApiResponse<PagedResponse<ReportResponse>>> getReports(
            @RequestParam(value = "status", required = false) ReportStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PagedResponse<ReportResponse> reports = reportService.getReports(status, pageable);
        return ResponseEntity.ok(ApiResponse.ok(reports));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Get safety reports within geographic radius (public)")
    public ResponseEntity<ApiResponse<List<ReportResponse>>> getNearbyReports(
            @RequestParam("lat") double latitude,
            @RequestParam("lon") double longitude,
            @RequestParam(value = "radiusMeters", defaultValue = "3000") double radiusMeters,
            @RequestParam(value = "limit", defaultValue = "25") int limit) {
        List<ReportResponse> reports = reportService.getNearbyReports(latitude, longitude, radiusMeters, limit);
        return ResponseEntity.ok(ApiResponse.ok(reports));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get details of a specific report (public)")
    public ResponseEntity<ApiResponse<ReportResponse>> getReportById(
            @PathVariable("id") UUID reportId) {
        ReportResponse report = reportService.getReportById(reportId);
        return ResponseEntity.ok(ApiResponse.ok(report));
    }

    @PostMapping("/{id}/verify")
    @Operation(summary = "Confirm or dispute a safety report (authenticated)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<ReportVerificationResponse>> verifyReport(
            @PathVariable("id") UUID reportId,
            @Valid @RequestBody VerifyReportRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        ReportVerificationResponse response = reportService.verifyReport(userId, reportId, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Verification recorded"));
    }

    @PostMapping(value = "/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload image attachment for a report")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadAttachment(
            @RequestParam("file") MultipartFile file) throws IOException {
        String reference = storageProvider.storeAttachment(file.getBytes(), file.getOriginalFilename(), file.getContentType());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(Map.of("fileReference", reference), "Attachment uploaded successfully"));
    }
}
