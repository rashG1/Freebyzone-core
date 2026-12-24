package com.freebyzone.core.shop;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ShopRepository extends JpaRepository<Shop, UUID> {

    Optional<Shop> findByOwnerIdAndStatusNot(UUID ownerId, ShopStatus status);

    Optional<Shop> findByIdAndStatus(UUID id, ShopStatus status);

    Optional<Shop> findByIdAndStatusNot(UUID id, ShopStatus status);

    Slice<Shop> findByStatusOrderByCreatedAt(ShopStatus status, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Shop s WHERE s.ownerId = :ownerId AND s.status = :status")
    Optional<Shop> lockByOwner(UUID ownerId, ShopStatus status);
}
