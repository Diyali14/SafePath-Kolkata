package com.safepath.kolkata.safety.repository;

import com.safepath.kolkata.safety.entity.SafetyZone;
import com.safepath.kolkata.safety.entity.SafetyZoneType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SafetyZoneRepository extends JpaRepository<SafetyZone, UUID> {

    List<SafetyZone> findByZoneType(SafetyZoneType zoneType);

    @Query(value = """
            SELECT sz.* FROM safety_zones sz
            WHERE ST_DWithin(
                sz.geometry::geography,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
                :radiusMeters
            )
            ORDER BY ST_Distance(
                sz.geometry::geography,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography
            ) ASC
            LIMIT :maxResults
            """, nativeQuery = true)
    List<SafetyZone> findNearbySafetyZones(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters,
            @Param("maxResults") int maxResults);
}
