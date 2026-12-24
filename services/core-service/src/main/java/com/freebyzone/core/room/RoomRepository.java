package com.freebyzone.core.room;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RoomRepository extends JpaRepository<Room, UUID> {

    String WITH_SHOP = """
            SELECT new com.freebyzone.core.room.RoomOfShop(r, s)
            FROM Room r JOIN Shop s ON s.id = r.shopId
            """;

    String OPEN = WITH_SHOP + """
            WHERE r.status = com.freebyzone.core.room.RoomStatus.ACTIVE AND r.planEndsAt > :now
              AND s.status = com.freebyzone.core.shop.ShopStatus.APPROVED
            """;

    long countByShopIdAndStatusNot(UUID shopId, RoomStatus status);

    boolean existsByLinkAndStatusNotAndIdNot(String link, RoomStatus status, UUID id);

    Optional<Room> findByIdAndShopIdAndStatusNot(UUID id, UUID shopId, RoomStatus status);

    List<Room> findByShopIdAndStatusNotOrderByCreatedAt(UUID shopId, RoomStatus status);

    @Query(WITH_SHOP + "WHERE r.id = :id AND r.status <> com.freebyzone.core.room.RoomStatus.DELETED")
    Optional<RoomOfShop> findWithShop(UUID id);

    @Query(WITH_SHOP + "WHERE r.requestedPlan IS NOT NULL ORDER BY r.updatedAt")
    Slice<RoomOfShop> findWaiting(Pageable page);

    @Query(WITH_SHOP + "WHERE r.status = :status ORDER BY r.createdAt DESC")
    Slice<RoomOfShop> findByStatus(RoomStatus status, Pageable page);

    @Query(OPEN + "AND r.link = :link")
    Optional<RoomOfShop> findOpen(String link, Instant now);

    @Query(OPEN + "ORDER BY CASE WHEN r.plan IN :featuredPlans THEN 0 ELSE 1 END, r.name, r.id")
    Slice<RoomOfShop> findOpen(List<String> featuredPlans, Instant now, Pageable page);
}
