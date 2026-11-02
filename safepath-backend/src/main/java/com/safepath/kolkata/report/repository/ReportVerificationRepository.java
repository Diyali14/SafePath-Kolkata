package com.safepath.kolkata.report.repository;

import com.safepath.kolkata.report.dto.VerificationStatus;
import com.safepath.kolkata.report.entity.ReportVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReportVerificationRepository extends JpaRepository<ReportVerification, UUID> {

    Optional<ReportVerification> findByReportIdAndUserId(UUID reportId, UUID userId);

    long countByReportIdAndVerificationStatus(UUID reportId, VerificationStatus verificationStatus);
}
