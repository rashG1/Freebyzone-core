package com.freebyzone.core.admin;

import static org.assertj.core.api.Assertions.assertThat;

import com.freebyzone.core.support.IntegrationTest;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SummaryTest extends IntegrationTest {

    @Test
    void adminsSeeWhatIsWaitingAndLive() {
        Map<String, Object> before = read(get(admin, "/api/admin/summary"));
        approvedShop(owner);
        read(post(owner, "/api/rooms", roomRequest("room", newLink())));
        claim(customer, publish(owner, null, offerDetails("INSTANT", 5)));

        Map<String, Object> after = read(get(admin, "/api/admin/summary"));

        assertThat(more(before, after, "approvedShops")).isEqualTo(1);
        assertThat(more(before, after, "waitingRooms")).isEqualTo(1);
        assertThat(more(before, after, "liveOffers")).isEqualTo(1);
        assertThat(more(before, after, "claims")).isEqualTo(1);
        get(owner, "/api/admin/summary").expectStatus().isForbidden();
    }

    private static int more(Map<String, Object> before, Map<String, Object> after, String name) {
        return (int) after.get(name) - (int) before.get(name);
    }
}
