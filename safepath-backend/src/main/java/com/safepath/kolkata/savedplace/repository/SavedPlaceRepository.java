package com.safepath.kolkata.savedplace.repository;

import com.safepath.kolkata.savedplace.entity.SavedPlace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SavedPlaceRepository extends JpaRepository<SavedPlace, UUID> {

    Page<SavedPlace> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    Optional<SavedPlace> findByIdAndUserId(UUID id, UUID userId);

    void deleteByIdAndUserId(UUID id, UUID userId);
}
