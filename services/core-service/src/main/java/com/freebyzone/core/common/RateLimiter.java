package com.freebyzone.core.common;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class RateLimiter {

    private static final Logger log = LoggerFactory.getLogger(RateLimiter.class);
    private static final Duration WINDOW = Duration.ofMinutes(1);
    private static final RedisScript<Long> COUNT = RedisScript.of("""
            local tries = redis.call('INCR', KEYS[1])
            if tries == 1 then redis.call('PEXPIRE', KEYS[1], ARGV[1]) end
            return tries
            """, Long.class);

    private final StringRedisTemplate redis;

    public RateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void check(String action, UUID userId, int perMinute) {
        if (tries("limits:" + action + ":" + userId) > perMinute) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many tries. Wait a minute and try again.");
        }
    }

    private long tries(String key) {
        try {
            return redis.execute(COUNT, List.of(key), String.valueOf(WINDOW.toMillis()));
        } catch (DataAccessException ex) {
            log.debug("Redis did not answer, so this request is not counted", ex);
            return 0;
        }
    }
}
