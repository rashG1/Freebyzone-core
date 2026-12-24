package com.freebyzone.core.common;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public final class DbTime {

    private DbTime() {
    }

    public static OffsetDateTime now() {
        return of(Instant.now());
    }

    public static OffsetDateTime of(Instant time) {
        return time.atOffset(ZoneOffset.UTC);
    }
}
