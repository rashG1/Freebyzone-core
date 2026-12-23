package com.freebyzone.core.draw;

import com.freebyzone.core.common.DbTime;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class DrawStore {

    private final JdbcClient jdbc;

    public DrawStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<UUID> lockClosedBefore(Instant time) {
        return jdbc.sql("""
                        SELECT id FROM offers
                        WHERE kind = 'DRAW' AND drawn_at IS NULL AND removed_at IS NULL
                          AND entry_print IS NULL AND closes_at <= :time
                        ORDER BY closes_at LIMIT 1 FOR UPDATE SKIP LOCKED
                        """)
                .param("time", DbTime.of(time))
                .query(UUID.class)
                .optional();
    }

    public void publishEntryList(UUID offerId) {
        jdbc.sql("""
                        UPDATE offers SET (entry_count, entry_print) = (
                            SELECT count(*), encode(sha256(convert_to(
                                       coalesce(string_agg(id || ':' || user_id, ',' ORDER BY id), ''), 'UTF8')), 'hex')
                            FROM claims WHERE offer_id = :offerId AND status = 'ENTERED')
                        WHERE id = :offerId
                        """)
                .param("offerId", offerId)
                .update();
    }

    public Optional<UUID> lockReadyAt(Instant time) {
        return jdbc.sql("""
                        SELECT id FROM offers
                        WHERE kind = 'DRAW' AND drawn_at IS NULL AND removed_at IS NULL
                          AND entry_print IS NOT NULL AND results_at <= :time
                        ORDER BY closes_at LIMIT 1 FOR UPDATE SKIP LOCKED
                        """)
                .param("time", DbTime.of(time))
                .query(UUID.class)
                .optional();
    }

    public void pickWinners(UUID offerId, String seed, int standbyPerPrize, Instant now, Instant confirmBy) {
        jdbc.sql("""
                        WITH places AS (
                            SELECT id, row_number() OVER (
                                ORDER BY sha256(convert_to(:seed || ':' || id, 'UTF8')), id) AS place
                            FROM claims WHERE offer_id = :offerId AND status = 'ENTERED'),
                        prizes AS (
                            UPDATE offers SET drawn_at = :now, draw_seed = :seed WHERE id = :offerId RETURNING stock)
                        UPDATE claims c
                        SET draw_place = p.place,
                            status = CASE WHEN p.place <= stock THEN 'WON'
                                          WHEN p.place <= stock * (1 + :standbyPerPrize) THEN 'STANDBY'
                                          ELSE 'NOT_SELECTED' END,
                            confirm_by = CASE WHEN p.place <= stock THEN :confirmBy END
                        FROM places p CROSS JOIN prizes
                        WHERE c.id = p.id
                        """)
                .param("seed", seed)
                .param("offerId", offerId)
                .param("standbyPerPrize", standbyPerPrize)
                .param("now", DbTime.of(now))
                .param("confirmBy", DbTime.of(confirmBy))
                .update();
    }

    public Optional<UUID> lockWithMissedPrizes(Instant time) {
        return jdbc.sql("""
                        SELECT id FROM offers
                        WHERE id IN (SELECT offer_id FROM claims WHERE status = 'WON' AND confirm_by <= :time)
                        LIMIT 1 FOR UPDATE SKIP LOCKED
                        """)
                .param("time", DbTime.of(time))
                .query(UUID.class)
                .optional();
    }

    public void passOnMissedPrizes(UUID offerId, Instant now, Instant confirmBy) {
        int missed = jdbc.sql("""
                        UPDATE claims SET status = 'EXPIRED', confirm_by = NULL
                        WHERE offer_id = :offerId AND status = 'WON' AND confirm_by <= :now
                        """)
                .param("offerId", offerId)
                .param("now", DbTime.of(now))
                .update();
        jdbc.sql("""
                        UPDATE claims c SET status = 'WON', confirm_by = LEAST(:confirmBy, o.use_until)
                        FROM offers o
                        WHERE o.id = :offerId AND o.use_until > :now
                          AND c.id IN (SELECT id FROM claims WHERE offer_id = :offerId AND status = 'STANDBY'
                                       ORDER BY draw_place LIMIT :missed)
                        """)
                .param("offerId", offerId)
                .param("now", DbTime.of(now))
                .param("confirmBy", DbTime.of(confirmBy))
                .param("missed", missed)
                .update();
    }
}
