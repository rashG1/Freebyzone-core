package com.freebyzone.core.offer;

import com.freebyzone.core.common.DbTime;
import com.freebyzone.core.common.ListPage;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SimplePropertyRowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class OfferQueries {

    private static final String COLUMNS = """
            SELECT o.id, o.kind, o.category, o.title, o.about, o.conditions, o.stock, o.remaining,
                   o.opens_at, o.closes_at, o.results_at, o.use_until, o.image_id,
                   o.pin IS NOT NULL AND r.id IS NOT NULL AS pinned,
                   CASE WHEN o.closes_at <= :now THEN 'CLOSED'
                        WHEN o.opens_at > :now THEN 'UPCOMING'
                        WHEN o.remaining = 0 AND o.kind = 'INSTANT' THEN 'SOLD_OUT'
                        ELSE 'LIVE' END AS state,
                   s.id AS shop_id, s.name AS shop_name, s.place AS shop_place,
                   r.link AS room_link, r.name AS room_name,
                   CASE WHEN o.kind = 'DRAW' THEN
                       COALESCE(o.entry_count, (SELECT count(*) FROM claims e WHERE e.offer_id = o.id)) END AS entries,
                   o.entry_print, o.draw_seed, o.drawn_at
            """;

    private static final String TABLES = """
            FROM offers o
            JOIN shops s ON s.id = o.shop_id
            LEFT JOIN rooms r ON r.id = o.room_id AND r.status = 'ACTIVE' AND r.plan_ends_at > :now
            """;

    private static final String MINE = COLUMNS + """
                 , o.room_id, o.pin, o.mode = 'QUEUED' AS keep_order, n.claimed, n.used
            """ + TABLES + """
            CROSS JOIN LATERAL (
                SELECT count(*) FILTER (WHERE c.status IN ('RESERVED', 'REDEEMED')) AS claimed,
                       count(*) FILTER (WHERE c.status = 'REDEEMED') AS used
                FROM claims c WHERE c.offer_id = o.id) n
            WHERE o.removed_at IS NULL AND s.owner_id = :ownerId AND s.status <> 'DELETED'
            """;

    private static final RowMapper<OfferView> VIEW = new SimplePropertyRowMapper<>(OfferView.class);

    private static final RowMapper<MyOffer> MY_OFFER = (row, number) -> new MyOffer(
            VIEW.mapRow(row, number),
            row.getObject("room_id", UUID.class),
            row.getObject("pin", Integer.class),
            row.getBoolean("keep_order"),
            row.getInt("claimed"),
            row.getInt("used"));

    private final JdbcClient jdbc;

    public OfferQueries(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public ListPage<OfferView> list(OfferFilter filter, Pageable page) {
        return ListPage.of(jdbc.sql(COLUMNS + TABLES + """
                        WHERE o.removed_at IS NULL AND o.closes_at > :now AND s.status = 'APPROVED'
                          AND (CAST(:kind AS varchar) IS NULL OR o.kind = :kind)
                          AND (CAST(:shopId AS uuid) IS NULL OR o.shop_id = :shopId)
                          AND (CAST(:roomId AS uuid) IS NULL OR r.id = :roomId)
                          AND (CAST(:search AS varchar) IS NULL
                               OR position(lower(:search) IN lower(o.title || ' ' || o.about || ' ' || s.name)) > 0)
                        ORDER BY CASE WHEN CAST(:roomId AS uuid) IS NOT NULL THEN o.pin END NULLS LAST,
                                 CASE WHEN o.remaining = 0 THEN 2 WHEN o.opens_at > :now THEN 1 ELSE 0 END,
                                 o.closes_at, o.id
                        LIMIT :limit OFFSET :offset
                        """)
                .param("now", DbTime.now())
                .param("kind", filter.kind() == null ? null : filter.kind().name())
                .param("shopId", filter.shopId())
                .param("roomId", filter.roomId())
                .param("search", filter.search())
                .param("limit", page.getPageSize() + 1)
                .param("offset", page.getOffset())
                .query(VIEW)
                .list(), page.getPageSize());
    }

    public Optional<OfferView> find(UUID offerId) {
        return jdbc.sql(COLUMNS + TABLES + "WHERE o.id = :id AND o.removed_at IS NULL AND s.status = 'APPROVED'")
                .param("now", DbTime.now())
                .param("id", offerId)
                .query(VIEW)
                .optional();
    }

    public ListPage<MyOffer> mine(UUID ownerId, Pageable page) {
        return ListPage.of(jdbc.sql(MINE + """
                        ORDER BY o.closes_at <= :now, abs(extract(epoch FROM o.closes_at - :now)), o.id
                        LIMIT :limit OFFSET :offset
                        """)
                .param("now", DbTime.now())
                .param("ownerId", ownerId)
                .param("limit", page.getPageSize() + 1)
                .param("offset", page.getOffset())
                .query(MY_OFFER)
                .list(), page.getPageSize());
    }

    public Optional<MyOffer> mine(UUID ownerId, UUID offerId) {
        return jdbc.sql(MINE + "AND o.id = :id")
                .param("now", DbTime.now())
                .param("ownerId", ownerId)
                .param("id", offerId)
                .query(MY_OFFER)
                .optional();
    }

    public int countLive(UUID shopId, UUID roomId) {
        return jdbc.sql("""
                        SELECT count(*) FROM offers
                        WHERE shop_id = :shopId AND room_id IS NOT DISTINCT FROM CAST(:roomId AS uuid)
                          AND removed_at IS NULL AND closes_at > :now
                        """)
                .param("now", DbTime.now())
                .param("shopId", shopId)
                .param("roomId", roomId)
                .query(Integer.class)
                .single();
    }
}
