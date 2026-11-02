package com.safepath.kolkata.admin;

import com.safepath.kolkata.admin.dto.AdminDashboardResponse;
import com.safepath.kolkata.admin.dto.UpdateReportStatusRequest;
import com.safepath.kolkata.admin.entity.AdminAuditLog;
import com.safepath.kolkata.admin.repository.AdminAuditLogRepository;
import com.safepath.kolkata.admin.service.AdminService;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.emergency.repository.SosEventRepository;
import com.safepath.kolkata.report.dto.ReportResponse;
import com.safepath.kolkata.report.dto.ReportStatus;
import com.safepath.kolkata.report.entity.Report;
import com.safepath.kolkata.report.repository.ReportRepository;
import com.safepath.kolkata.safety.repository.SafetyZoneRepository;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private SosEventRepository sosEventRepository;

    @Mock
    private SafetyZoneRepository safetyZoneRepository;

    @Mock
    private AdminAuditLogRepository auditLogRepository;

    private AdminService adminService;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(userRepository, reportRepository, sosEventRepository, safetyZoneRepository, auditLogRepository);
    }

    @Test
    @DisplayName("Should compile operations dashboard metrics")
    void testGetDashboard() {
        when(userRepository.count()).thenReturn(50L);
        when(reportRepository.count()).thenReturn(15L);
        when(reportRepository.findByStatus(eq(ReportStatus.SUBMITTED), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(reportRepository.findByStatus(eq(ReportStatus.VERIFIED), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(sosEventRepository.count()).thenReturn(5L);
        when(sosEventRepository.findAll()).thenReturn(List.of());
        when(safetyZoneRepository.count()).thenReturn(12L);

        AdminDashboardResponse dashboard = adminService.getDashboard();

        assertThat(dashboard).isNotNull();
        assertThat(dashboard.getTotalUsers()).isEqualTo(50L);
        assertThat(dashboard.getTotalReports()).isEqualTo(15L);
        assertThat(dashboard.getTotalSafetyZones()).isEqualTo(12L);
    }

    @Test
    @DisplayName("Should moderate report status and persist administrative audit log")
    void testModerateReportStatus() {
        UUID adminId = UUID.randomUUID();
        UUID reportId = UUID.randomUUID();

        User admin = User.builder().id(adminId).email("admin@safepathkolkata.org").build();
        Report report = Report.builder()
                .id(reportId)
                .location(GeometryUtil.createPoint(22.5726, 88.3639))
                .status(ReportStatus.SUBMITTED)
                .build();

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));
        when(reportRepository.save(any(Report.class))).thenAnswer(i -> i.getArgument(0));
        when(userRepository.findById(adminId)).thenReturn(Optional.of(admin));

        UpdateReportStatusRequest request = UpdateReportStatusRequest.builder()
                .status(ReportStatus.RESOLVED)
                .reason("Addressed by city municipal lighting team")
                .build();

        ReportResponse response = adminService.updateReportStatus(adminId, reportId, request, "127.0.0.1");

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(ReportStatus.RESOLVED);
        verify(auditLogRepository).save(any(AdminAuditLog.class));
    }
}
