package com.safepath.kolkata.report.service;

import com.safepath.kolkata.common.dto.PagedResponse;
import com.safepath.kolkata.common.exception.ResourceNotFoundException;
import com.safepath.kolkata.common.exception.ValidationException;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.report.dto.*;
import com.safepath.kolkata.report.entity.Report;
import com.safepath.kolkata.report.entity.ReportAttachment;
import com.safepath.kolkata.report.entity.ReportVerification;
import com.safepath.kolkata.report.repository.ReportAttachmentRepository;
import com.safepath.kolkata.report.repository.ReportRepository;
import com.safepath.kolkata.report.repository.ReportVerificationRepository;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Point;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final ReportRepository reportRepository;
    private final ReportAttachmentRepository attachmentRepository;
    private final ReportVerificationRepository verificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public ReportResponse createReport(UUID userId, CreateReportRequest request) {
        GeometryUtil.validateCoordinates(request.getLocation().getLatitude(), request.getLocation().getLongitude());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Point point = GeometryUtil.createPoint(
                request.getLocation().getLatitude(),
                request.getLocation().getLongitude()
        );

        Report report = Report.builder()
                .user(user)
                .category(request.getCategory())
                .description(request.getDescription().trim())
                .location(point)
                .incidentTime(request.getIncidentTime())
                .status(ReportStatus.SUBMITTED)
                .attachments(new ArrayList<>())
                .verifications(new ArrayList<>())
                .build();

        if (request.getAttachments() != null) {
            for (String fileRef : request.getAttachments()) {
                ReportAttachment attachment = ReportAttachment.builder()
                        .report(report)
                        .fileReference(fileRef)
                        .contentType("image/jpeg")
                        .build();
                report.getAttachments().add(attachment);
            }
        }

        Report saved = reportRepository.save(report);
        log.info("New safety report created with id: {} [Category: {}]", saved.getId(), saved.getCategory());
        return ReportResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ReportResponse> getReports(ReportStatus status, Pageable pageable) {
        Page<Report> page;
        if (status != null) {
            page = reportRepository.findByStatus(status, pageable);
        } else {
            page = reportRepository.findAll(pageable);
        }

        Page<ReportResponse> responsePage = page.map(ReportResponse::from);
        return PagedResponse.from(responsePage);
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> getNearbyReports(double latitude, double longitude, double radiusMeters, int limit) {
        GeometryUtil.validateCoordinates(latitude, longitude);
        double boundedRadius = Math.min(Math.max(radiusMeters, 100.0), 20000.0);
        int boundedLimit = Math.min(Math.max(limit, 1), 100);

        List<Report> reports = reportRepository.findNearbyReports(latitude, longitude, boundedRadius, boundedLimit);
        return reports.stream()
                .map(r -> {
                    ReportResponse resp = ReportResponse.from(r);
                    resp.setDistanceMeters(GeometryUtil.haversineDistanceMeters(
                            latitude, longitude, resp.getLocation().getLatitude(), resp.getLocation().getLongitude()));
                    return resp;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public ReportResponse getReportById(UUID reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report", "id", reportId));
        return ReportResponse.from(report);
    }

    @Transactional
    public ReportVerificationResponse verifyReport(UUID userId, UUID reportId, VerifyReportRequest request) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report", "id", reportId));

        if (report.getUser().getId().equals(userId)) {
            throw new ValidationException("You cannot verify your own report");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        ReportVerification verification = verificationRepository.findByReportIdAndUserId(reportId, userId)
                .orElseGet(() -> ReportVerification.builder()
                        .report(report)
                        .user(user)
                        .build());

        verification.setVerificationStatus(request.getVerificationStatus());
        verificationRepository.save(verification);

        // Moderation auto-adjustment
        long confirmations = verificationRepository.countByReportIdAndVerificationStatus(reportId, VerificationStatus.CONFIRMED);
        long disputes = verificationRepository.countByReportIdAndVerificationStatus(reportId, VerificationStatus.DISPUTED);

        if (confirmations >= 3 && report.getStatus() == ReportStatus.SUBMITTED) {
            report.setStatus(ReportStatus.VERIFIED);
            reportRepository.save(report);
            log.info("Report {} promoted to VERIFIED status via community consensus", reportId);
        } else if (disputes >= 4 && report.getStatus() == ReportStatus.VERIFIED) {
            report.setStatus(ReportStatus.UNDER_REVIEW);
            reportRepository.save(report);
            log.info("Report {} flagged UNDER_REVIEW due to community disputes", reportId);
        }

        return ReportVerificationResponse.builder()
                .reportId(reportId)
                .confirmationsCount(confirmations)
                .disputesCount(disputes)
                .currentStatus(report.getStatus())
                .build();
    }
}
