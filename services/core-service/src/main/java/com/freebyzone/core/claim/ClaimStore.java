package com.freebyzone.core.claim;

import com.freebyzone.core.common.DbTime;
import com.freebyzone.core.common.ListPage;
import com.freebyzone.core.offer.OfferKind;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SimplePropertyRowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ClaimStore {

    private static final String OFFER_IS_LIVE = """
            o.id = :offerId AND o.kind = :kind AND o.removed_at IS NULL AND o.opens_at <= :at AND o.closes_at > :at
            AND EXISTS (SELECT 1 FROM shops s WHERE s.id = o.shop_id AND s.status = 'APPROVED')
            """;

    private static final String TAKE_AN_ITEM = """
            WITH taken AS (
                UPDATE offers o SET remaining = remaining - 1
                WHERE o.remaining > 0
                  AND NOT EXISTS (SELECT 1 FROM claims c WHERE c.offer_id = :offerId AND c.user_id = :userId)
                  AND %s
                RETURNING o.id)
            INSERT INTO claims (offer_id, user_id, status, code, created_at)
            SELECT id, :userId, :status, :code, :at FROM taken
            """.formatted(OFFER_IS_LIVE);

    private static final String JOIN_THE_OFFER = """
            INSERT INTO claims (offer_id, user_id, status, code, created_at)
            SELECT o.id, :userId, :status, :code, :at FROM offers o WHERE o.entry_print IS NULL AND %s
            FOR KEY SHARE OF o
            ON CONFLICT (offer_id, user_id) DO NOTHING
            """.formatted(OFFER_IS_LIVE);

    private static final String VIEW = """
            SELECT c.offer_id, o.kind, o.category, o.title, o.conditions, o.image_id,
                   s.id AS shop_id, s.name AS shop_name, s.place AS shop_place,
                   CASE WHEN c.status = 'RESERVED' AND o.use_until <= :now THEN 'EXPIRED' ELSE c.status END AS status,
                   CASE WHEN c.status = 'RESERVED' AND o.use_until > :now THEN c.code END AS code,
                   CASE WHEN c.status = 'STANDBY' THEN
                       (SELECT count(*) FROM claims w WHERE w.offer_id = c.offer_id
                           AND w.status = 'STANDBY' AND w.draw_place <= c.draw_place) END AS standby_number,
                   c.created_at AS claimed_at, o.use_until, o.results_at, c.confirm_by, c.redeemed_at
            FROM claims c
            JOIN offers o ON o.id = c.offer_id
            JOIN shops s ON s.id = o.shop_id
            WHERE c.user_id = :userId
            """;

    private static final RowMapper<ClaimView> CLAIM = new SimplePropertyRowMapper<>(ClaimView.class);
    private static final RowMapper<OpenOffer> OFFER = new SimplePropertyRowMapper<>(OpenOffer.class);

    private final JdbcClient jdbc;

    public ClaimStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<OpenOffer> findOffer(UUID offerId) {
        return jdbc.sql("SELECT kind, mode, opens_at, closes_at FROM offers WHERE id = :id AND removed_at IS NULL")
                .param("id", offerId)
                .query(OFFER)
                .optional();
    }

    public boolean save(ClaimJob job, OfferKind kind) {
        boolean draw = kind == OfferKind.DRAW;
        return jdbc.sql(kind == OfferKind.INSTANT ? TAKE_AN_ITEM : JOIN_THE_OFFER)
                .param("offerId", job.offerId())
                .param("userId", job.userId())
                .param("at", DbTime.of(job.requestedAt()))
                .param("kind", kind.name())
                .param("status", (draw ? ClaimStatus.ENTERED : ClaimStatus.RESERVED).name())
                .param("code", draw ? null : ClaimCodes.next())
                .update() == 1;
    }

    public boolean exists(UUID userId, UUID offerId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM claims WHERE offer_id = :offerId AND user_id = :userId)")
                .param("offerId", offerId)
                .param("userId", userId)
                .query(Boolean.class)
                .single();
    }

    public Optional<Refusal> whyNot(ClaimJob job) {
        return jdbc.sql("""
                        SELECT CASE WHEN o.removed_at IS NOT NULL OR s.status <> 'APPROVED' THEN 'REMOVED'
                                    WHEN o.opens_at > :at THEN 'NOT_OPEN'
                                    WHEN o.closes_at <= :at OR o.entry_print IS NOT NULL THEN 'CLOSED'
                                    WHEN o.kind = 'INSTANT' AND o.remaining = 0 THEN 'SOLD_OUT' END
                        FROM offers o JOIN shops s ON s.id = o.shop_id
                        WHERE o.id = :offerId
                        """)
                .param("offerId", job.offerId())
                .param("at", DbTime.of(job.requestedAt()))
                .query((row, number) -> Optional.ofNullable(row.getString(1)).map(Refusal::valueOf))
                .optional()
                .orElseGet(() -> Optional.of(Refusal.REMOVED));
    }

    public Optional<ClaimView> find(UUID userId, UUID offerId) {
        return jdbc.sql(VIEW + "AND c.offer_id = :offerId")
                .param("now", DbTime.now())
                .param("userId", userId)
                .param("offerId", offerId)
                .query(CLAIM)
                .optional();
    }

    public ListPage<ClaimView> list(UUID userId, Pageable page) {
        return ListPage.of(jdbc.sql(VIEW + "ORDER BY c.id DESC LIMIT :limit OFFSET :offset")
                .param("now", DbTime.now())
                .param("userId", userId)
                .param("limit", page.getPageSize() + 1)
                .param("offset", page.getOffset())
                .query(CLAIM)
                .list(), page.getPageSize());
    }

    public void cancelWaiting(UUID offerId) {
        jdbc.sql("""
                        UPDATE claims SET status = 'CANCELLED', confirm_by = NULL
                        WHERE offer_id = :offerId AND status IN ('ENTERED', 'WON', 'STANDBY')
                        """)
                .param("offerId", offerId)
                .update();
    }

    public void cancelAllOfShop(UUID shopId) {
        jdbc.sql("""
                        UPDATE claims SET status = 'CANCELLED', confirm_by = NULL
                        WHERE offer_id IN (SELECT id FROM offers WHERE shop_id = :shopId)
                          AND status IN ('RESERVED', 'ENTERED', 'WON', 'STANDBY')
                        """)
                .param("shopId", shopId)
                .update();
    }

    public void cancelAllOfUser(UUID userId) {
        jdbc.sql("""
                        UPDATE claims SET status = 'CANCELLED', confirm_by = NULL
                        WHERE user_id = :userId AND status IN ('RESERVED', 'ENTERED', 'WON', 'STANDBY')
                        """)
                .param("userId", userId)
                .update();
    }

    public boolean confirmPrize(UUID userId, UUID offerId) {
        return jdbc.sql("""
                        UPDATE claims SET status = 'RESERVED', code = :code
                        WHERE offer_id = :offerId AND user_id = :userId AND status = 'WON' AND confirm_by > :now
                        """)
                .param("code", ClaimCodes.next())
                .param("offerId", offerId)
                .param("userId", userId)
                .param("now", DbTime.now())
                .update() == 1;
    }
}
