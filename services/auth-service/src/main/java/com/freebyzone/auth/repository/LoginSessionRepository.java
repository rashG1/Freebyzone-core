package com.freebyzone.auth.repository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.freebyzone.auth.entity.LoginSession;

public interface LoginSessionRepository extends JpaRepository<LoginSession, UUID> {

    @Modifying
    @Query("""
            UPDATE LoginSession s SET s.tokenHash = :newHash
             WHERE s.id = :id AND s.tokenHash = :oldHash
               AND s.revokedAt IS NULL AND s.expiresAt > :now
            """)
    int rotate(UUID id, String oldHash, String newHash, Instant now);

    @Modifying
    @Query("UPDATE LoginSession s SET s.revokedAt = :now WHERE s.id = :id AND s.revokedAt IS NULL")
    int revoke(UUID id, Instant now);

    @Modifying
    @Query("UPDATE LoginSession s SET s.revokedAt = :now WHERE s.userId = :userId AND s.revokedAt IS NULL")
    int revokeAllOf(UUID userId, Instant now);

    @Modifying
    @Query("""
            UPDATE LoginSession s SET s.revokedAt = :now
             WHERE s.id = :id AND s.tokenHash = :hash AND s.revokedAt IS NULL
            """)
    int revokeCurrent(UUID id, String hash, Instant now);
}
