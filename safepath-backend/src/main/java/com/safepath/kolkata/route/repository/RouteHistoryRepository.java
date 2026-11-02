package com.safepath.kolkata.route.repository;

import com.safepath.kolkata.route.entity.RouteHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RouteHistoryRepository extends JpaRepository<RouteHistory, UUID> {

    Page<RouteHistory> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    Optional<RouteHistory> findByIdAndUserId(UUID id, UUID userId);

    void deleteByIdAndUserId(UUID id, UUID userId);
}
