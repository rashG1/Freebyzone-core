package com.freebyzone.core.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.freebyzone.core.support.IntegrationTest;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

class ClaimTest extends IntegrationTest {

    @Test
    void aDirectClaimIsSavedAtOnce() {
        approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, offerDetails("INSTANT", 5));

        Map<String, Object> answer = claim(customer, offer);

        assertThat(answer).containsEntry("state", "SAVED");
        assertThat(claimIn(answer)).containsEntry("status", "RESERVED").containsEntry("title", "Free coffee")
                .extractingByKey("code").asString().matches("[2-9A-HJKMNP-Z]{8}");
        assertThat(remaining(offer)).isEqualTo(4);
    }

    @Test
    void askingAgainGivesTheSameClaim() {
        approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, offerDetails("INSTANT", 5));

        Object code = claimIn(claim(customer, offer)).get("code");
        assertThat(claimIn(claim(customer, offer))).containsEntry("code", code);

        assertThat(remaining(offer)).isEqualTo(4);
        assertThat(claims(offer)).isEqualTo(1);
    }

    @Test
    void aQueuedClaimIsAnsweredByAWorker() {
        approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, with(offerDetails("INSTANT", 1), "keepOrder", true));

        assertThat(claim(customer, offer)).containsEntry("state", "PENDING");
        assertThat(finalAnswer(customer, offer)).containsEntry("state", "SAVED");

        UUID late = UUID.randomUUID();
        claim(late, offer);
        assertThat(finalAnswer(late, offer)).containsEntry("state", "REFUSED").containsEntry("reason", "SOLD_OUT")
                .containsEntry("message", "Sold out. All items were claimed.");
    }

    @Test
    void addedItemsCanBeClaimedAfterSellingOut() {
        approvedShop(owner);
        Map<String, Object> details = offerDetails("INSTANT", 1);
        Map<String, Object> offer = publish(owner, null, details);
        claim(customer, offer);
        UUID late = UUID.randomUUID();
        assertThat(claim(late, offer)).containsEntry("reason", "SOLD_OUT");
        assertThat(claim(late, offer)).containsEntry("reason", "SOLD_OUT");

        read(put(owner, "/api/offers/" + offer.get("id"), with(details, "stock", 2)));

        assertThat(claim(late, offer)).containsEntry("state", "SAVED");
    }

    @Test
    void askingAgainAfterSellingOutOrClosingStillShowsTheClaim() {
        approvedShop(owner);
        Map<String, Object> details = offerDetails("INSTANT", 1);
        Map<String, Object> offer = publish(owner, null, details);
        Object code = claimIn(claim(customer, offer)).get("code");
        assertThat(claim(UUID.randomUUID(), offer)).containsEntry("reason", "SOLD_OUT");
        assertThat(claimIn(claim(customer, offer))).containsEntry("code", code);

        read(put(owner, "/api/offers/" + offer.get("id"), with(details, "stock", 2)));
        close(offer);
        assertThat(claimIn(claim(customer, offer))).containsEntry("code", code);
    }

    @Test
    void openOffersHaveNoLimit() {
        approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, offerDetails("OPEN", null));
        for (int i = 0; i < 5; i++) {
            assertThat(claim(UUID.randomUUID(), offer)).containsEntry("state", "SAVED");
        }
        assertThat(claims(offer)).isEqualTo(5);
    }

    @Test
    void offersThatAreNotLiveAreRefused() {
        UUID shopId = approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, offerDetails("INSTANT", 5));

        read(post(admin, "/api/admin/shops/" + shopId + "/decision", Map.of("decision", "SUSPEND", "note", "Spam.")));
        assertThat(claim(customer, offer)).containsEntry("reason", "REMOVED");
        read(post(admin, "/api/admin/shops/" + shopId + "/decision", Map.of("decision", "RESTORE")));

        close(offer);
        assertThat(claim(customer, offer)).containsEntry("reason", "CLOSED");
        assertThat(claims(offer)).isZero();

        Map<String, Object> removed = publish(owner, null, offerDetails("INSTANT", 5));
        delete(owner, "/api/offers/" + removed.get("id")).expectStatus().isNoContent();
        post(customer, "/api/claims", Map.of("offerId", removed.get("id"))).expectStatus().isNotFound();
        post(customer, "/api/claims", Map.of("offerId", UUID.randomUUID())).expectStatus().isNotFound();
    }

    @Test
    void myClaimsAreOnlyMine() {
        approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, offerDetails("INSTANT", 5));
        claim(customer, offer);

        assertThat((List<?>) read(get(customer, "/api/claims")).get("items")).hasSize(1);
        assertThat((List<?>) read(get(UUID.randomUUID(), "/api/claims")).get("items")).isEmpty();
        assertThat(answer(UUID.randomUUID(), offer)).containsEntry("state", "NONE");
        asGuest(HttpMethod.GET, "/api/claims").expectStatus().isUnauthorized();
        asGuest(HttpMethod.POST, "/api/claims").expectStatus().isUnauthorized();
    }

    @Test
    void tooManyTriesAreStopped() {
        approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, offerDetails("INSTANT", 5));
        for (int i = 0; i < 30; i++) {
            claim(customer, offer);
        }
        post(customer, "/api/claims", Map.of("offerId", offer.get("id"))).expectStatus().isEqualTo(429);
        assertThat(claim(UUID.randomUUID(), offer)).containsEntry("state", "SAVED");
    }

    @Test
    void deletingAShopCancelsItsClaims() {
        UUID shopId = approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, offerDetails("INSTANT", 5));
        claim(customer, offer);

        delete(admin, "/api/admin/shops/" + shopId).expectStatus().isNoContent();

        assertThat(claimIn(answer(customer, offer))).containsEntry("status", "CANCELLED")
                .containsEntry("code", null);
    }

    @Test
    void claimsWorkWhileRedisDoesNotAnswer() {
        approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, offerDetails("INSTANT", 1));
        REDIS.getDockerClient().pauseContainerCmd(REDIS.getContainerId()).exec();
        try {
            assertThat(claim(customer, offer)).containsEntry("state", "SAVED");
            assertThat(claim(UUID.randomUUID(), offer)).containsEntry("reason", "SOLD_OUT");
            assertThat(answer(customer, offer)).containsEntry("state", "SAVED");
        } finally {
            REDIS.getDockerClient().unpauseContainerCmd(REDIS.getContainerId()).exec();
        }
        assertThat(claims(offer)).isEqualTo(1);
    }

    private Map<String, Object> finalAnswer(UUID user, Map<String, Object> offer) {
        return await().atMost(Duration.ofSeconds(10))
                .until(() -> answer(user, offer), answer -> !answer.get("state").equals("PENDING"));
    }

    private void close(Map<String, Object> offer) {
        jdbc.sql("UPDATE offers SET opens_at = opens_at - interval '2 hours', closes_at = closes_at - interval '2 hours' "
                + "WHERE id = ?").param(idOf(offer)).update();
    }

    private int remaining(Map<String, Object> offer) {
        return count("SELECT remaining FROM offers WHERE id = ?", offer);
    }

    private int claims(Map<String, Object> offer) {
        return count("SELECT count(*) FROM claims WHERE offer_id = ?", offer);
    }

    private int count(String sql, Map<String, Object> offer) {
        return jdbc.sql(sql).param(idOf(offer)).query(Integer.class).single();
    }
}
