package com.freebyzone.core.redemption;

import com.freebyzone.core.common.DbTime;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SimplePropertyRowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RedemptionStore {

    private static final RowMapper<ScannedClaim> CLAIM = new SimplePropertyRowMapper<>(ScannedClaim.class);

    private final JdbcClient jdbc;

    public RedemptionStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<ScannedClaim> find(UUID ownerId, String code) {
        return jdbc.sql("""
                        SELECT o.id AS offer_id, o.title, o.conditions,
                               CASE WHEN c.status = 'RESERVED' AND o.use_until <= :now THEN 'EXPIRED'
                                    ELSE c.status END AS status,
                               c.created_at AS claimed_at, o.use_until, c.redeemed_at
                        FROM claims c
                        JOIN offers o ON o.id = c.offer_id
                        JOIN shops s ON s.id = o.shop_id
                        WHERE c.code = :code AND s.owner_id = :ownerId AND s.status = 'APPROVED'
                        """)
                .param("now", DbTime.now())
                .param("code", code)
                .param("ownerId", ownerId)
                .query(CLAIM)
                .optional();
    }

    public boolean use(UUID ownerId, String code) {
        return jdbc.sql("""
                        UPDATE claims c SET status = 'REDEEMED', redeemed_at = :now, redeemed_by = :ownerId
                        FROM offers o JOIN shops s ON s.id = o.shop_id
                        WHERE c.code = :code AND c.status = 'RESERVED' AND o.id = c.offer_id AND o.use_until > :now
                          AND s.owner_id = :ownerId AND s.status = 'APPROVED'
                        """)
                .param("now", DbTime.now())
                .param("ownerId", ownerId)
                .param("code", code)
                .update() == 1;
    }

    public List<DayVisits> visitsSince(UUID ownerId, Instant start, ZoneId timeZone) {
        return jdbc.sql("""
                        SELECT CAST(c.redeemed_at AT TIME ZONE :zone AS date) AS day, count(*) AS visits
                        FROM claims c
                        JOIN offers o ON o.id = c.offer_id
                        JOIN shops s ON s.id = o.shop_id
                        WHERE s.owner_id = :ownerId AND s.status <> 'DELETED'
                          AND c.status = 'REDEEMED' AND c.redeemed_at >= :start
                        GROUP BY 1
                        """)
                .param("zone", timeZone.getId())
                .param("ownerId", ownerId)
                .param("start", DbTime.of(start))
                .query((row, number) -> new DayVisits(row.getObject("day", LocalDate.class), row.getInt("visits")))
                .list();
    }
}
