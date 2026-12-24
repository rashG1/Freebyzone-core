package com.freebyzone.core.admin;

import com.freebyzone.core.common.DbTime;
import java.time.OffsetDateTime;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/summary")
public class SummaryController {

    private final JdbcClient jdbc;

    public SummaryController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    Summary lastWeek() {
        OffsetDateTime now = DbTime.now();
        return jdbc.sql("""
                        SELECT (SELECT count(*) FROM shops WHERE status = 'PENDING') AS waiting_shops,
                               (SELECT count(*) FROM rooms WHERE requested_plan IS NOT NULL) AS waiting_rooms,
                               (SELECT count(*) FROM shops WHERE status = 'APPROVED') AS approved_shops,
                               (SELECT count(*) FROM rooms WHERE status = 'ACTIVE' AND plan_ends_at > :now) AS open_rooms,
                               (SELECT count(*) FROM offers
                                WHERE removed_at IS NULL AND closes_at > :now AND opens_at <= :now) AS live_offers,
                               (SELECT count(*) FROM claims WHERE created_at >= :weekAgo) AS claims,
                               (SELECT count(*) FROM claims
                                WHERE status = 'REDEEMED' AND redeemed_at >= :weekAgo) AS visits
                        """)
                .param("now", now)
                .param("weekAgo", now.minusWeeks(1))
                .query(Summary.class)
                .single();
    }
}
