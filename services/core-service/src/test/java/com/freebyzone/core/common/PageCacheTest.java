package com.freebyzone.core.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.freebyzone.core.support.IntegrationTest;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"spring.cache.type=redis", "freebyzone.pages.keep-for=3s"})
class PageCacheTest extends IntegrationTest {

    private String offerPage;
    private List<String> pages;

    @BeforeEach
    void open() {
        approvedShop(owner);
        Map<String, Object> room = openRoom(owner, "premium");
        offerPage = "/api/offers/" + publish(owner, room.get("id"), offerDetails("INSTANT", 5)).get("id");
        pages = List.of("/api/offers?roomId=" + room.get("id"), offerPage, "/api/rooms",
                "/api/rooms/" + room.get("link"));
    }

    @Test
    void everyPageIsTheSameFromRedisAsFromTheDatabase() {
        for (String page : pages) {
            assertThat(show(page)).as(page).isEqualTo(show(page));
        }
    }

    @Test
    void pagesAreKeptForAFewSecondsOnly() {
        assertThat(show(offerPage)).containsEntry("title", "Free coffee");
        jdbc.sql("UPDATE offers SET title = 'Free tea' WHERE title = 'Free coffee'").update();

        assertThat(show(offerPage)).containsEntry("title", "Free coffee");
        await().atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> assertThat(show(offerPage)).containsEntry("title", "Free tea"));
    }

    @Test
    void pagesStillOpenWhenRedisIsDown() {
        REDIS.getDockerClient().pauseContainerCmd(REDIS.getContainerId()).exec();
        try {
            pages.forEach(this::show);
        } finally {
            REDIS.getDockerClient().unpauseContainerCmd(REDIS.getContainerId()).exec();
        }
    }

    private Map<String, Object> show(String page) {
        return read(asGuest(HttpMethod.GET, page));
    }
}
