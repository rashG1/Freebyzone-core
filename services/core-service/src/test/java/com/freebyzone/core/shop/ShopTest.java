package com.freebyzone.core.shop;

import static org.assertj.core.api.Assertions.assertThat;

import com.freebyzone.core.support.IntegrationTest;
import com.freebyzone.core.support.TestTokens;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

class ShopTest extends IntegrationTest {

    @Test
    void anyoneCanSeeThePlans() {
        asGuest(HttpMethod.GET, "/api/plans").expectStatus().isOk().expectBody()
                .jsonPath("$.free.name").isEqualTo("Free")
                .jsonPath("$.free.ownRoom").isEqualTo(false)
                .jsonPath("$.free.liveOffers").isEqualTo(2)
                .jsonPath("$.premium.featured").isEqualTo(true);
    }

    @Test
    void aShopIsPublicOnlyAfterAnAdminApprovesIt() {
        Map<String, Object> shop = read(post(owner, "/api/shops", shopDetails("Hela Kottu House")));
        assertThat(shop).containsEntry("status", "PENDING");
        String path = "/api/shops/" + shop.get("id");
        asGuest(HttpMethod.GET, path).expectStatus().isNotFound();

        read(post(admin, "/api/admin/shops/" + shop.get("id") + "/decision", Map.of("decision", "APPROVE")));

        asGuest(HttpMethod.GET, path).expectStatus().isOk().expectBody()
                .jsonPath("$.name").isEqualTo("Hela Kottu House")
                .jsonPath("$.ownerId").doesNotExist();
    }

    @Test
    void aPersonCanHaveOneShop() {
        read(post(owner, "/api/shops", shopDetails("First Shop")));
        post(owner, "/api/shops", shopDetails("Second Shop")).expectStatus().isEqualTo(409);
    }

    @Test
    void aRefusedShopCanBeFixedAndSentAgain() {
        String decision = "/api/admin/shops/" + read(post(owner, "/api/shops", shopDetails("Star Gift"))).get("id") + "/decision";

        post(admin, decision, Map.of("decision", "REFUSE")).expectStatus().isBadRequest();
        read(post(admin, decision, Map.of("decision", "REFUSE", "note", "The address was not found.")));
        assertThat(read(get(owner, "/api/shops/mine")))
                .containsEntry("status", "REFUSED")
                .containsEntry("reviewNote", "The address was not found.");

        assertThat(read(put(owner, "/api/shops/mine", shopDetails("Star Gift Centre"))))
                .containsEntry("status", "PENDING")
                .containsEntry("name", "Star Gift Centre");
    }

    @Test
    void anApprovedNameStaysTheSame() {
        approvedShop(owner);
        put(owner, "/api/shops/mine", shopDetails("Famous Brand")).expectStatus().isEqualTo(409);
        put(owner, "/api/shops/mine", shopDetails("Lake Road Cafe")).expectStatus().isOk();
    }

    @Test
    void aSuspendedShopIsHiddenUntilItIsRestored() {
        UUID shopId = approvedShop(owner);
        String decision = "/api/admin/shops/" + shopId + "/decision";

        read(post(admin, decision, Map.of("decision", "SUSPEND", "note", "Refused valid claims.")));
        asGuest(HttpMethod.GET, "/api/shops/" + shopId).expectStatus().isNotFound();
        post(admin, decision, Map.of("decision", "APPROVE")).expectStatus().isEqualTo(409);

        read(post(admin, decision, Map.of("decision", "RESTORE")));
        asGuest(HttpMethod.GET, "/api/shops/" + shopId).expectStatus().isOk();
    }

    @Test
    void anAdminCanDeleteAShopAndTheActionIsRecorded() {
        UUID shopId = approvedShop(owner);
        delete(admin, "/api/admin/shops/" + shopId).expectStatus().isNoContent();

        get(owner, "/api/shops/mine").expectStatus().isNotFound();
        delete(admin, "/api/admin/shops/" + shopId).expectStatus().isNotFound();
        assertThat(jdbc.sql("SELECT action FROM admin_actions WHERE target_id = ? ORDER BY id").param(shopId)
                .query(String.class).list()).containsExactly("SHOP_APPROVE", "SHOP_DELETE");
        read(post(owner, "/api/shops", shopDetails("A New Start")));
    }

    @Test
    void wrongDetailsAreExplained() {
        post(owner, "/api/shops", Map.of("name", "A", "about", "Short", "place", "", "phone", "077")).expectStatus()
                .isBadRequest().expectBody()
                .jsonPath("$.detail").isEqualTo("Please check the details you entered.")
                .jsonPath("$.errors.length()").value(count -> assertThat((Integer) count).isGreaterThanOrEqualTo(4));
    }

    @Test
    void onlyAdminsReachTheAdminPart() {
        get(owner, "/api/admin/shops").expectStatus().isForbidden();
        delete(owner, "/api/admin/shops/" + UUID.randomUUID()).expectStatus().isForbidden();
        asGuest(HttpMethod.GET, "/api/admin/shops").expectStatus().isUnauthorized();
        asGuest(HttpMethod.GET, "/api/shops/mine").expectStatus().isUnauthorized();
        asGuest(HttpMethod.GET, "/api/anything").expectStatus().isUnauthorized();
        get(admin, "/api/admin/shops").expectStatus().isOk();
    }

    @Test
    void falseTokensAreRefused() {
        Stream.of(TestTokens.wrongIssuer(admin), TestTokens.wrongAudience(admin), TestTokens.expired(admin),
                        TestTokens.signedByStranger(admin), "not-a-token")
                .forEach(token -> withToken(token, HttpMethod.GET, "/api/admin/shops", null)
                        .expectStatus().isUnauthorized());
    }
}
