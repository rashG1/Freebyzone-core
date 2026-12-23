package com.freebyzone.core.offer;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface OfferRepository extends JpaRepository<Offer, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Offer o WHERE o.id = :id AND o.removedAt IS NULL")
    Optional<Offer> lock(UUID id);

    @Modifying
    @Query("UPDATE Offer o SET o.pin = NULL WHERE o.roomId = :roomId AND o.pin = :pin AND o.id <> :newOwner")
    void freePin(UUID roomId, int pin, UUID newOwner);

    @Modifying
    @Query("UPDATE Offer o SET o.remaining = o.remaining + :added WHERE o.id = :id")
    void addItems(UUID id, int added);

    @Modifying
    @Query("UPDATE Offer o SET o.roomId = NULL, o.pin = NULL WHERE o.roomId = :roomId")
    void moveToCommonDashboard(UUID roomId);

    @Modifying
    @Query("UPDATE Offer o SET o.removedAt = :now, o.pin = NULL WHERE o.shopId = :shopId AND o.removedAt IS NULL")
    void removeAllOf(UUID shopId, Instant now);
}
