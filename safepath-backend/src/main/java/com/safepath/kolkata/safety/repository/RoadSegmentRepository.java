package com.safepath.kolkata.safety.repository;

import com.safepath.kolkata.safety.entity.RoadSegment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RoadSegmentRepository extends JpaRepository<RoadSegment, UUID> {
}
