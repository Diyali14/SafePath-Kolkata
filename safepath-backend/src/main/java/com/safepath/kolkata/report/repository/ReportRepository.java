package com.safepath.kolkata.report.repository;

import com.safepath.kolkata.report.dto.ReportStatus;
import com.safepath.kolkata.report.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReportRepository extends JpaRepository<Report, UUID> {

    Page<Report> findByStatus(ReportStatus status, Pageable pageable);

    Page<Report> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    @Query(value = """
            SELECT r.* FROM reports r
            WHERE ST_DWithin(
                r.location::geography,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
                :radiusMeters
            )
            AND r.status IN ('SUBMITTED', 'UNDER_REVIEW', 'VERIFIED')
            ORDER BY ST_Distance(
                r.location::geography,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography
            ) ASC
            LIMIT :maxResults
            """, nativeQuery = true)
    List<Report> findNearbyReports(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters,
            @Param("maxResults") int maxResults);

    @Query(value = """
            SELECT COUNT(r.id) FROM reports r
            WHERE ST_DWithin(
                r.location::geography,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
                :radiusMeters
            )
            AND r.status IN ('SUBMITTED', 'UNDER_REVIEW', 'VERIFIED')
            """, nativeQuery = true)
    long countNearbyActiveReports(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters);
}
