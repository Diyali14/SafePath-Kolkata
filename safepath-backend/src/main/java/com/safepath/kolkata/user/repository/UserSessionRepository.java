package com.safepath.kolkata.user.repository;

import com.safepath.kolkata.user.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {

    Optional<UserSession> findByRefreshTokenHash(String refreshTokenHash);

    List<UserSession> findAllByUserId(UUID userId);

    void deleteAllByUserId(UUID userId);

    void deleteByExpiresAtBefore(Instant now);
}
