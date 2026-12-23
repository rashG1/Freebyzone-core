package com.freebyzone.core.draw;

import static org.assertj.core.api.Assertions.assertThat;

import com.freebyzone.core.support.IntegrationTest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;

class DrawTest extends IntegrationTest {

    @Autowired
    private DrawJob job;

    @Test
    void theEntryListIsPublishedBeforeWinnersArePicked() {
        Map<String, Object> draw = drawWithEntries(1, 3);
        moveBack(draw, "70 minutes");
        job.run();

        Map<String, Object> published = read(asGuest(HttpMethod.GET, "/api/offers/" + draw.get("id")));
        String entries = jdbc.sql("SELECT id || ':' || user_id FROM claims WHERE offer_id = ? ORDER BY id")
                .param(idOf(draw)).query(String.class).list().stream().collect(Collectors.joining(","));
        assertThat(published).containsEntry("entries", 3).containsEntry("entryPrint", sha256(entries))
                .containsEntry("drawnAt", null).containsEntry("drawSeed", null);
        assertThat(claim(UUID.randomUUID(), draw)).containsEntry("state", "REFUSED").containsEntry("reason", "CLOSED");
    }

    @Test
    void winnersAreRandomAndCheckable() {
        Map<String, Object> draw = drawWithEntries(2, 7);
        moveBack(draw, "3 hours");
        job.run();

        assertThat(count(draw, "WON")).isEqualTo(2);
        assertThat(count(draw, "STANDBY")).isEqualTo(2);
        assertThat(count(draw, "NOT_SELECTED")).isEqualTo(3);

        String seed = (String) read(asGuest(HttpMethod.GET, "/api/offers/" + draw.get("id"))).get("drawSeed");
        List<Long> ids = jdbc.sql("SELECT id FROM claims WHERE offer_id = ? ORDER BY draw_place").param(idOf(draw))
                .query(Long.class).list();
        assertThat(ids).isSortedAccordingTo(Comparator.comparing(id -> sha256(seed + ":" + id)));
    }

    @Test
    void aWinnerConfirmsAndGetsACode() {
        Map<String, Object> draw = publish(shop(), null, offerDetails("DRAW", 1));
        assertThat(claimIn(claim(customer, draw))).containsEntry("status", "ENTERED").containsEntry("code", null);
        post(customer, "/api/claims/" + draw.get("id") + "/confirm", null).expectStatus().isEqualTo(409);
        moveBack(draw, "3 hours");
        job.run();
        assertThat(claimIn(answer(customer, draw))).containsEntry("status", "WON");

        Map<String, Object> confirmed = claimIn(read(post(customer, "/api/claims/" + draw.get("id") + "/confirm", null)));

        assertThat(confirmed).containsEntry("status", "RESERVED");
        assertThat((String) confirmed.get("code")).hasSize(8);
        post(customer, "/api/claims/" + draw.get("id") + "/confirm", null).expectStatus().isEqualTo(409);
    }

    @Test
    void anUnconfirmedPrizeGoesToTheNextPerson() {
        Map<String, Object> draw = drawWithEntries(1, 3);
        moveBack(draw, "3 hours");
        job.run();
        UUID winner = userAt(draw, 1);
        UUID next = userAt(draw, 2);
        assertThat(claimIn(answer(next, draw))).containsEntry("status", "STANDBY").containsEntry("standbyNumber", 1);

        jdbc.sql("UPDATE claims SET confirm_by = now() - interval '1 minute' WHERE offer_id = ? AND status = 'WON'")
                .param(idOf(draw)).update();
        job.run();

        assertThat(claimIn(answer(winner, draw))).containsEntry("status", "EXPIRED");
        assertThat(claimIn(answer(next, draw))).containsEntry("status", "WON");
        assertThat(count(draw, "WON")).isEqualTo(1);
        post(winner, "/api/claims/" + draw.get("id") + "/confirm", null).expectStatus().isEqualTo(409);
    }

    @Test
    void aDrawWithoutEntriesFinishesQuietly() {
        Map<String, Object> draw = drawWithEntries(5, 0);
        moveBack(draw, "3 hours");
        job.run();
        assertThat(read(asGuest(HttpMethod.GET, "/api/offers/" + draw.get("id")))).containsEntry("entries", 0)
                .extractingByKey("drawnAt").isNotNull();
    }

    @Test
    void removingADrawCancelsItsEntries() {
        UUID shopOwner = shop();
        Map<String, Object> draw = publish(shopOwner, null, offerDetails("DRAW", 1));
        claim(customer, draw);
        delete(shopOwner, "/api/offers/" + draw.get("id")).expectStatus().isNoContent();
        assertThat(claimIn(answer(customer, draw))).containsEntry("status", "CANCELLED");
    }

    private Map<String, Object> drawWithEntries(int prizes, int entries) {
        Map<String, Object> draw = publish(shop(), null, offerDetails("DRAW", prizes));
        Stream.generate(UUID::randomUUID).limit(entries).forEach(user ->
                assertThat(claim(user, draw)).containsEntry("state", "SAVED"));
        return draw;
    }

    private UUID shop() {
        approvedShop(owner);
        return owner;
    }

    private void moveBack(Map<String, Object> draw, String time) {
        jdbc.sql("""
                        UPDATE offers SET opens_at = opens_at - CAST(:time AS interval),
                            closes_at = closes_at - CAST(:time AS interval), results_at = results_at - CAST(:time AS interval)
                        WHERE id = :id
                        """)
                .param("time", time).param("id", idOf(draw)).update();
    }

    private int count(Map<String, Object> draw, String status) {
        return jdbc.sql("SELECT count(*) FROM claims WHERE offer_id = ? AND status = ?")
                .param(idOf(draw)).param(status).query(Integer.class).single();
    }

    private UUID userAt(Map<String, Object> draw, int place) {
        return jdbc.sql("SELECT user_id FROM claims WHERE offer_id = ? AND draw_place = ?")
                .param(idOf(draw)).param(place).query(UUID.class).single();
    }

    private static String sha256(String text) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
