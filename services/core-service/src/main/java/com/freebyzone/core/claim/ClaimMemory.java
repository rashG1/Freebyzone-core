package com.freebyzone.core.claim;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class ClaimMemory {

    private static final Logger log = LoggerFactory.getLogger(ClaimMemory.class);
    private static final String PENDING = "PENDING";

    private final StringRedisTemplate redis;
    private final ClaimSettings settings;

    public ClaimMemory(StringRedisTemplate redis, ClaimSettings settings) {
        this.redis = redis;
        this.settings = settings;
    }

    public Optional<ClaimAnswer> recall(UUID userId, UUID offerId) {
        return ask(() -> {
            List<String> found = redis.opsForValue().multiGet(List.of(answer(userId, offerId), soldOut(offerId)));
            return PENDING.equals(found.getFirst()) ? PENDING : found.getLast();
        }).map(ClaimMemory::read);
    }

    public Optional<ClaimAnswer> answerTo(UUID userId, UUID offerId) {
        return ask(() -> redis.opsForValue().get(answer(userId, offerId))).map(ClaimMemory::read);
    }

    public boolean isSoldOut(UUID offerId) {
        return ask(() -> redis.hasKey(soldOut(offerId))).orElse(false);
    }

    public void pending(ClaimJob job) {
        write(answer(job.userId(), job.offerId()), PENDING, settings.pendingMemory());
    }

    public void refused(ClaimJob job, Refusal reason) {
        write(answer(job.userId(), job.offerId()), reason.name(), settings.answerMemory());
        if (reason == Refusal.SOLD_OUT) {
            write(soldOut(job.offerId()), reason.name(), settings.answerMemory());
        }
    }

    public void forget(ClaimJob job) {
        ask(() -> redis.delete(answer(job.userId(), job.offerId())));
    }

    public void forgetSoldOut(UUID offerId) {
        ask(() -> redis.delete(soldOut(offerId)));
    }

    private void write(String key, String value, Duration keepFor) {
        ask(() -> {
            redis.opsForValue().set(key, value, keepFor);
            return value;
        });
    }

    private static <T> Optional<T> ask(Supplier<T> question) {
        try {
            return Optional.ofNullable(question.get());
        } catch (DataAccessException ex) {
            log.debug("Redis did not answer, so PostgreSQL decides alone", ex);
            return Optional.empty();
        }
    }

    private static ClaimAnswer read(String value) {
        return value.equals(PENDING) ? ClaimAnswer.pending() : ClaimAnswer.refused(Refusal.valueOf(value));
    }

    private static String answer(UUID userId, UUID offerId) {
        return "claims:{" + offerId + "}:" + userId;
    }

    private static String soldOut(UUID offerId) {
        return "claims:{" + offerId + "}:sold-out";
    }
}
