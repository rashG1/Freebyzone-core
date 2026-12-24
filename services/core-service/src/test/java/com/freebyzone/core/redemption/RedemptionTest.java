package com.freebyzone.core.redemption;

import static org.assertj.core.api.Assertions.assertThat;

import com.freebyzone.core.support.IntegrationTest;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.client.RestTestClient;

class RedemptionTest extends IntegrationTest {

    @Test
    void aCodeWorksOnceForTheRightShop() {
        approvedShop(owner);
        UUID otherOwner = UUID.randomUUID();
        approvedShop(otherOwner);
        String code = codeOf(claim(customer, publish(owner, null, offerDetails("INSTANT", 5))));

        scan(otherOwner, "", code).expectStatus().isNotFound();
        scan(customer, "", code).expectStatus().isNotFound();
        assertThat(read(scan(owner, "/check", code))).containsEntry("status", "RESERVED")
                .containsEntry("title", "Free coffee");

        assertThat(read(scan(owner, "", code.substring(0, 4).toLowerCase() + " " + code.substring(4))))
                .containsEntry("status", "REDEEMED");

        scan(owner, "", code).expectStatus().isEqualTo(409).expectBody()
                .jsonPath("$.detail").isEqualTo("This code was already used.");
        assertThat(read(scan(owner, "/check", code))).containsEntry("status", "REDEEMED");
    }

    @Test
    void twoScansAtTheSameTimeUseTheCodeOnce() throws Exception {
        approvedShop(owner);
        String code = codeOf(claim(customer, publish(owner, null, offerDetails("INSTANT", 5))));

        Callable<Integer> useIt = () -> scan(owner, "", code).returnResult(byte[].class).getStatus().value();
        try (ExecutorService together = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Integer>> answers = together.invokeAll(Stream.generate(() -> useIt).limit(8).toList());
            assertThat(answers).extracting(Future::get).containsOnlyOnce(200).filteredOn(status -> status == 409).hasSize(7);
        }
    }

    @Test
    void anOldCodeIsRefused() {
        approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, offerDetails("INSTANT", 5));
        String code = codeOf(claim(customer, offer));
        jdbc.sql("""
                        UPDATE offers SET opens_at = opens_at - interval '1 day', closes_at = closes_at - interval '1 day',
                            use_until = use_until - interval '1 day' WHERE id = ?
                        """).param(idOf(offer)).update();

        assertThat(read(scan(owner, "/check", code))).containsEntry("status", "EXPIRED");
        scan(owner, "", code).expectStatus().isEqualTo(409).expectBody()
                .jsonPath("$.detail").isEqualTo("The time to use this offer has ended.");
        assertThat(claimIn(answer(customer, offer))).containsEntry("status", "EXPIRED").containsEntry("code", null);
    }

    @Test
    void visitsAreCountedForEachDay() {
        approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, offerDetails("OPEN", null));
        read(scan(owner, "", codeOf(claim(customer, offer))));
        read(scan(owner, "", codeOf(claim(UUID.randomUUID(), offer))));
        claim(UUID.randomUUID(), offer);

        get(owner, "/api/redemptions/visits").expectStatus().isOk().expectBody()
                .jsonPath("$.length()").isEqualTo(7)
                .jsonPath("$[6].visits").isEqualTo(2)
                .jsonPath("$[0].visits").isEqualTo(0);
        assertThat(read(get(owner, "/api/offers/mine/" + offer.get("id")))).containsEntry("claimed", 3)
                .containsEntry("used", 2);
        asGuest(HttpMethod.GET, "/api/redemptions/visits").expectStatus().isUnauthorized();
    }

    private RestTestClient.ResponseSpec scan(UUID user, String action, String code) {
        return post(user, "/api/redemptions" + action, Map.of("code", code));
    }

    private static String codeOf(Map<String, Object> answer) {
        return (String) claimIn(answer).get("code");
    }
}
