package com.safepath.kolkata.admin.controller;

import com.safepath.kolkata.admin.dto.AdminDashboardResponse;
import com.safepath.kolkata.admin.dto.AuditLogResponse;
import com.safepath.kolkata.admin.dto.UpdateReportStatusRequest;
import com.safepath.kolkata.admin.service.AdminService;
import com.safepath.kolkata.common.dto.ApiResponse;
import com.safepath.kolkata.common.dto.PagedResponse;
import com.safepath.kolkata.common.security.SecurityUtils;
import com.safepath.kolkata.report.dto.ReportResponse;
import com.safepath.kolkata.report.dto.ReportStatus;
import com.safepath.kolkata.safety.dto.SafetyZoneResponse;
import com.safepath.kolkata.safety.service.SafetyService;
import com.safepath.kolkata.user.dto.UserProfileResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Administration", description = "Operational dashboard, user moderation, report review, and audit logs")
public class AdminController {

    private final AdminService adminService;
    private final SafetyService safetyService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get high-level operations dashboard metrics")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getDashboard() {
        AdminDashboardResponse dashboard = adminService.getDashboard();
        return ResponseEntity.ok(ApiResponse.ok(dashboard));
    }

    @GetMapping("/users")
    @Operation(summary = "Get paginated list of all user accounts")
    public ResponseEntity<ApiResponse<PagedResponse<UserProfileResponse>>> getUsers(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PagedResponse<UserProfileResponse> users = adminService.getAllUsers(pageable);
        return ResponseEntity.ok(ApiResponse.ok(users));
    }

    @GetMapping("/reports")
    @Operation(summary = "Get all reports with status filtering for moderation")
    public ResponseEntity<ApiResponse<PagedResponse<ReportResponse>>> getReports(
            @RequestParam(value = "status", required = false) ReportStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PagedResponse<ReportResponse> reports = adminService.getAllReports(status, pageable);
        return ResponseEntity.ok(ApiResponse.ok(reports));
    }

    @PutMapping("/reports/{id}/status")
    @Operation(summary = "Update report moderation status and record audit log")
    public ResponseEntity<ApiResponse<ReportResponse>> updateReportStatus(
            @PathVariable("id") UUID reportId,
            @Valid @RequestBody UpdateReportStatusRequest request,
            HttpServletRequest servletRequest) {
        UUID adminUserId = SecurityUtils.getCurrentUserId();
        String clientIp = servletRequest.getRemoteAddr();
        ReportResponse response = adminService.updateReportStatus(adminUserId, reportId, request, clientIp);
        return ResponseEntity.ok(ApiResponse.ok(response, "Report status updated"));
    }

    @GetMapping("/safety-data")
    @Operation(summary = "Get all safety infrastructure data for administrative review")
    public ResponseEntity<ApiResponse<List<SafetyZoneResponse>>> getSafetyData() {
        List<SafetyZoneResponse> zones = safetyService.getAllSafetyZones();
        return ResponseEntity.ok(ApiResponse.ok(zones));
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "Get paginated administrative audit logs")
    public ResponseEntity<ApiResponse<PagedResponse<AuditLogResponse>>> getAuditLogs(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PagedResponse<AuditLogResponse> logs = adminService.getAuditLogs(pageable);
        return ResponseEntity.ok(ApiResponse.ok(logs));
    }
}
