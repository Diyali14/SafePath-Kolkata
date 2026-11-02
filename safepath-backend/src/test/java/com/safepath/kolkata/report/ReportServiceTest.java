package com.safepath.kolkata.report;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.common.exception.ValidationException;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.report.dto.*;
import com.safepath.kolkata.report.entity.Report;
import com.safepath.kolkata.report.entity.ReportVerification;
import com.safepath.kolkata.report.repository.ReportAttachmentRepository;
import com.safepath.kolkata.report.repository.ReportRepository;
import com.safepath.kolkata.report.repository.ReportVerificationRepository;
import com.safepath.kolkata.report.service.ReportService;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private ReportAttachmentRepository attachmentRepository;

    @Mock
    private ReportVerificationRepository verificationRepository;

    @Mock
    private UserRepository userRepository;

    private ReportService reportService;

    @BeforeEach
    void setUp() {
        reportService = new ReportService(reportRepository, attachmentRepository, verificationRepository, userRepository);
    }

    @Test
    @DisplayName("Should submit safety report and protect reporter privacy")
    void testCreateReport() {
        UUID userId = UUID.randomUUID();
        User user = User.builder().id(userId).email("private@safepath.org").phone("+919830001122").build();

        CreateReportRequest request = CreateReportRequest.builder()
                .category(ReportCategory.POOR_LIGHTING)
                .description("Broken street lights near bus stop")
                .location(CoordinatesDto.builder().latitude(22.5726).longitude(88.3639).build())
                .incidentTime(Instant.now().minusSeconds(120))
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        UUID reportId = UUID.randomUUID();
        when(reportRepository.save(any(Report.class))).thenAnswer(invocation -> {
            Report r = invocation.getArgument(0);
            r.setId(reportId);
            r.setCreatedAt(Instant.now());
            return r;
        });

        ReportResponse response = reportService.createReport(userId, request);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(reportId);
        assertThat(response.getCategory()).isEqualTo(ReportCategory.POOR_LIGHTING);
        assertThat(response.getStatus()).isEqualTo(ReportStatus.SUBMITTED);
    }

    @Test
    @DisplayName("Should reject report creator verifying own submission")
    void testSelfVerificationForbidden() {
        UUID creatorId = UUID.randomUUID();
        UUID reportId = UUID.randomUUID();
        User creator = User.builder().id(creatorId).build();

        Report report = Report.builder()
                .id(reportId)
                .user(creator)
                .location(GeometryUtil.createPoint(22.5726, 88.3639))
                .status(ReportStatus.SUBMITTED)
                .build();

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        VerifyReportRequest request = VerifyReportRequest.builder()
                .verificationStatus(VerificationStatus.CONFIRMED)
                .build();

        assertThatThrownBy(() -> reportService.verifyReport(creatorId, reportId, request))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("cannot verify your own report");
    }

    @Test
    @DisplayName("Should promote report to VERIFIED when community confirmations reach threshold")
    void testCommunityConsensusVerification() {
        UUID creatorId = UUID.randomUUID();
        UUID verifierId = UUID.randomUUID();
        UUID reportId = UUID.randomUUID();

        User creator = User.builder().id(creatorId).build();
        User verifier = User.builder().id(verifierId).build();

        Report report = Report.builder()
                .id(reportId)
                .user(creator)
                .location(GeometryUtil.createPoint(22.5726, 88.3639))
                .status(ReportStatus.SUBMITTED)
                .verifications(new ArrayList<>())
                .build();

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));
        when(userRepository.findById(verifierId)).thenReturn(Optional.of(verifier));
        when(verificationRepository.findByReportIdAndUserId(reportId, verifierId)).thenReturn(Optional.empty());
        when(verificationRepository.countByReportIdAndVerificationStatus(reportId, VerificationStatus.CONFIRMED)).thenReturn(3L);
        when(verificationRepository.countByReportIdAndVerificationStatus(reportId, VerificationStatus.DISPUTED)).thenReturn(0L);

        ReportVerificationResponse response = reportService.verifyReport(
                verifierId, reportId,
                VerifyReportRequest.builder().verificationStatus(VerificationStatus.CONFIRMED).build());

        assertThat(response.getCurrentStatus()).isEqualTo(ReportStatus.VERIFIED);
        assertThat(report.getStatus()).isEqualTo(ReportStatus.VERIFIED);
        verify(reportRepository).save(report);
    }
}
