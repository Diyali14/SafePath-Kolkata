package com.safepath.kolkata.admin.service;

import com.safepath.kolkata.admin.dto.AdminDashboardResponse;
import com.safepath.kolkata.admin.dto.AuditLogResponse;
import com.safepath.kolkata.admin.dto.UpdateReportStatusRequest;
import com.safepath.kolkata.admin.entity.AdminAuditLog;
import com.safepath.kolkata.admin.repository.AdminAuditLogRepository;
import com.safepath.kolkata.common.dto.PagedResponse;
import com.safepath.kolkata.common.exception.ResourceNotFoundException;
import com.safepath.kolkata.emergency.dto.SosStatus;
import com.safepath.kolkata.emergency.repository.SosEventRepository;
import com.safepath.kolkata.report.dto.ReportResponse;
import com.safepath.kolkata.report.dto.ReportStatus;
import com.safepath.kolkata.report.entity.Report;
import com.safepath.kolkata.report.repository.ReportRepository;
import com.safepath.kolkata.safety.repository.SafetyZoneRepository;
import com.safepath.kolkata.user.dto.UserProfileResponse;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final ReportRepository reportRepository;
    private final SosEventRepository sosEventRepository;
    private final SafetyZoneRepository safetyZoneRepository;
    private final AdminAuditLogRepository auditLogRepository;

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        long totalUsers = userRepository.count();
        long totalReports = reportRepository.count();
        long pendingReports = reportRepository.findByStatus(ReportStatus.SUBMITTED, Pageable.unpaged()).getTotalElements();
        long verifiedReports = reportRepository.findByStatus(ReportStatus.VERIFIED, Pageable.unpaged()).getTotalElements();
        long totalSos = sosEventRepository.count();
        long activeSos = sosEventRepository.findAll().stream()
                .filter(s -> s.getStatus() == SosStatus.TRIGGERED)
                .count();
        long totalZones = safetyZoneRepository.count();

        return AdminDashboardResponse.builder()
                .totalUsers(totalUsers)
                .totalReports(totalReports)
                .pendingReports(pendingReports)
                .verifiedReports(verifiedReports)
                .totalSosEvents(totalSos)
                .activeSosEvents(activeSos)
                .totalSafetyZones(totalZones)
                .build();
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserProfileResponse> getAllUsers(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        return PagedResponse.from(page.map(UserProfileResponse::from));
    }

    @Transactional(readOnly = true)
    public PagedResponse<ReportResponse> getAllReports(ReportStatus status, Pageable pageable) {
        Page<Report> page;
        if (status != null) {
            page = reportRepository.findByStatus(status, pageable);
        } else {
            page = reportRepository.findAll(pageable);
        }
        return PagedResponse.from(page.map(ReportResponse::from));
    }

    @Transactional
    public ReportResponse updateReportStatus(UUID adminUserId, UUID reportId, UpdateReportStatusRequest request, String clientIp) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report", "id", reportId));

        ReportStatus oldStatus = report.getStatus();
        report.setStatus(request.getStatus());
        Report updated = reportRepository.save(report);

        logAction(
                adminUserId,
                "UPDATE_REPORT_STATUS",
                "REPORT",
                reportId.toString(),
                String.format("Status changed from %s to %s. Note: %s", oldStatus, request.getStatus(), request.getReason()),
                clientIp
        );

        return ReportResponse.from(updated);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AuditLogResponse> getAuditLogs(Pageable pageable) {
        Page<AdminAuditLog> page = auditLogRepository.findAllByOrderByCreatedAtDesc(pageable);
        return PagedResponse.from(page.map(AuditLogResponse::from));
    }

    @Transactional
    public void logAction(UUID adminUserId, String action, String entityType, String entityId, String details, String clientIp) {
        User admin = userRepository.findById(adminUserId).orElse(null);
        if (admin != null) {
            AdminAuditLog auditLog = AdminAuditLog.builder()
                    .adminUser(admin)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .details(details)
                    .ipAddress(clientIp)
                    .build();
            auditLogRepository.save(auditLog);
        }
    }
}
