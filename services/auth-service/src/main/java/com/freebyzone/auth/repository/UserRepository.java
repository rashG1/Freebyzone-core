package com.freebyzone.auth.repository;

import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.freebyzone.auth.entity.Role;
import com.freebyzone.auth.entity.User;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByPhone(String phone);

    boolean existsByPhone(String phone);

    boolean existsByRolesContaining(Role role);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> lock(UUID id);

    @Query("""
            SELECT u FROM User u
             WHERE u.status <> UserStatus.DELETED
               AND (LOWER(u.name) LIKE :pattern ESCAPE '\\' OR u.phone LIKE :pattern ESCAPE '\\')
             ORDER BY u.createdAt DESC, u.id
            """)
    Slice<User> search(String pattern, Pageable page);
}
