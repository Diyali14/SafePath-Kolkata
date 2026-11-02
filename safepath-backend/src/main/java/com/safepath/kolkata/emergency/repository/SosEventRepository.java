package com.safepath.kolkata.emergency.repository;

import com.safepath.kolkata.emergency.dto.SosStatus;
import com.safepath.kolkata.emergency.entity.SosEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SosEventRepository extends JpaRepository<SosEvent, UUID> {

    List<SosEvent> findByUserIdOrderByTriggeredAtDesc(UUID userId);

    Optional<SosEvent> findByIdAndUserId(UUID id, UUID userId);

    Optional<SosEvent> findFirstByUserIdAndStatusOrderByTriggeredAtDesc(UUID userId, SosStatus status);
}
