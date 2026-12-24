package com.freebyzone.core.claim;

import static org.assertj.core.api.Assertions.assertThat;

import com.freebyzone.core.support.IntegrationTest;
import com.freebyzone.core.support.TestTokens;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Version;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.json.JsonMapper;

class RushTest extends IntegrationTest {

    private static final int USERS = Integer.getInteger("rush.users", 600);
    private static final int ITEMS = Integer.getInteger("rush.items", 30);
    private static final int CONNECTIONS = 400;
    private static final long FIRST_CHECK = 1000;
    private static final long SLOWEST_CHECK = 8000;

    private final JsonMapper mapper = new JsonMapper();
    private final Semaphore connections = new Semaphore(CONNECTIONS);
    private final AtomicInteger byWorkers = new AtomicInteger();
    private final AtomicInteger busy = new AtomicInteger();

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void everyoneGetsAnAnswerAndNothingIsGivenTwice(boolean keepOrder) throws Exception {
        approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, with(offerDetails("INSTANT", ITEMS), "keepOrder", keepOrder));
        List<UUID> users = IntStream.range(0, USERS).mapToObj(number -> UUID.randomUUID()).toList();
        Map<UUID, String> answers = new ConcurrentHashMap<>();
        long start = System.nanoTime();

        try (HttpClient client = HttpClient.newBuilder().version(Version.HTTP_1_1).build();
             ExecutorService people = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Callable<String>> taps = users.stream().<Callable<String>>map(user -> () -> {
                String token = TestTokens.of(user, "CUSTOMER");
                return answers.put(user, answerFor(client, token, offer));
            }).toList();
            for (var tap : people.invokeAll(taps)) {
                tap.get();
            }
        }

        System.out.printf("RUSH keepOrder=%s: %d people, %d items, %d answers by workers, %d busy, %d ms%n",
                keepOrder, USERS, ITEMS, byWorkers.get(), busy.get(),
                Duration.ofNanos(System.nanoTime() - start).toMillis());
        assertThat(answers).hasSize(USERS);
        assertThat(answers.values()).filteredOn("SAVED"::equals).hasSize(ITEMS);
        assertThat(answers.values()).filteredOn("SOLD_OUT"::equals).hasSize(USERS - ITEMS);
        assertThat(jdbc.sql("SELECT count(*) FROM claims WHERE offer_id = ?").param(idOf(offer))
                .query(Integer.class).single()).isEqualTo(ITEMS);
        assertThat(jdbc.sql("SELECT remaining FROM offers WHERE id = ?").param(idOf(offer))
                .query(Integer.class).single()).isZero();
        assertThat(byWorkers.get()).isGreaterThan(keepOrder ? ITEMS - 1 : -1);
    }

    private String answerFor(HttpClient client, String token, Map<String, Object> offer) throws Exception {
        String body = "{\"offerId\":\"" + offer.get("id") + "\"}";
        Map<?, ?> answer = askUntilAnswered(client, token, "/api/claims", body);
        askUntilAnswered(client, token, "/api/claims", body);
        if (answer.get("state").equals("PENDING")) {
            byWorkers.incrementAndGet();
        }
        for (long wait = FIRST_CHECK; answer.get("state").equals("PENDING"); wait = Math.min(wait * 3 / 2, SLOWEST_CHECK)) {
            Thread.sleep(wait);
            answer = askUntilAnswered(client, token, "/api/claims/" + offer.get("id"), null);
        }
        return answer.get("state").equals("SAVED") ? "SAVED" : (String) answer.get("reason");
    }

    private Map<?, ?> askUntilAnswered(HttpClient client, String token, String path, String body) throws Exception {
        HttpResponse<String> response = send(client, token, path, body);
        while (response.statusCode() == HttpStatus.SERVICE_UNAVAILABLE.value()) {
            busy.incrementAndGet();
            Thread.sleep(FIRST_CHECK);
            response = send(client, token, path, body);
        }
        assertThat(response.statusCode()).as(response.body()).isIn(200, 202);
        return mapper.readValue(response.body(), Map.class);
    }

    private HttpResponse<String> send(HttpClient client, String token, String path, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .timeout(Duration.ofSeconds(60))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json");
        connections.acquire();
        try {
            return client.send((body == null ? request.GET() : request.POST(BodyPublishers.ofString(body))).build(),
                    BodyHandlers.ofString());
        } finally {
            connections.release();
        }
    }
}
