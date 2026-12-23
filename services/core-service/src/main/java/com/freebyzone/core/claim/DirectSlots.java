package com.freebyzone.core.claim;

import java.util.Optional;
import java.util.concurrent.Semaphore;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DirectSlots {

    private final Semaphore slots;

    public DirectSlots(ClaimSettings settings,
                       @Value("${spring.datasource.hikari.maximum-pool-size}") int databaseConnections) {
        if (settings.connections() >= databaseConnections) {
            throw new IllegalStateException(("Claims use %d database connections, so the pool needs more than %d. "
                    + "Give the pool more connections, or use fewer slots and workers.")
                    .formatted(settings.connections(), databaseConnections));
        }
        this.slots = new Semaphore(settings.directSlots());
    }

    public <T> Optional<T> tryNow(Supplier<T> work) {
        if (!slots.tryAcquire()) {
            return Optional.empty();
        }
        try {
            return Optional.of(work.get());
        } finally {
            slots.release();
        }
    }
}
