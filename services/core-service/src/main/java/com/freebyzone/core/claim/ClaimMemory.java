package com.freebyzone.core.claim;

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
    private static final String YES = "1";

    private final StringRedisTemplate redis;
    private final ClaimSettings settings;

    public ClaimMemory(StringRedisTemplate redis, ClaimSettings settings) {
        this.redis = redis;
        this.settings = settings;
    }

    public Optional<ClaimAnswer> recall(UUID userId, UUID offerId) {
        return ask(() -> redis.opsForValue().multiGet(List.of(waiting(userId, offerId), soldOut(offerId))))
                .flatMap(found -> {
                    if (found.getFirst() != null) {
                        return Optional.of(ClaimAnswer.pending());
                    }
                    return found.getLast() == null
                            ? Optional.empty()
                            : Optional.of(ClaimAnswer.refused(Refusal.SOLD_OUT));
                });
    }

    public boolean isSoldOut(UUID offerId) {
        return ask(() -> redis.hasKey(soldOut(offerId))).orElse(false);
    }

    public void markSoldOut(UUID offerId) {
        ask(() -> {
            redis.opsForValue().set(soldOut(offerId), YES, settings.soldOutMemory());
            return YES;
        });
    }

    public void clearSoldOut(UUID offerId) {
        ask(() -> redis.delete(soldOut(offerId)));
    }

    public void markWaiting(ClaimJob job) {
        ask(() -> {
            redis.opsForValue().set(waiting(job.userId(), job.offerId()), YES, settings.waitingMemory());
            return YES;
        });
    }

    public void clearWaiting(ClaimJob job) {
        ask(() -> redis.delete(waiting(job.userId(), job.offerId())));
    }

    private static <T> Optional<T> ask(Supplier<T> question) {
        try {
            return Optional.ofNullable(question.get());
        } catch (DataAccessException ex) {
            log.debug("Redis did not answer, so PostgreSQL decides alone", ex);
            return Optional.empty();
        }
    }

    private static String waiting(UUID userId, UUID offerId) {
        return "claims:{" + offerId + "}:waiting:" + userId;
    }

    private static String soldOut(UUID offerId) {
        return "claims:{" + offerId + "}:sold-out";
    }
}
