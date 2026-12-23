package com.freebyzone.core.claim;

import com.github.benmanes.caffeine.cache.AsyncLoadingCache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executors;
import org.springframework.stereotype.Component;

@Component
public class OpenOffers {

    private static final int MOST_OFFERS = 10_000;

    private final AsyncLoadingCache<UUID, Optional<OpenOffer>> offers;

    public OpenOffers(ClaimStore store, ClaimSettings settings) {
        this.offers = Caffeine.newBuilder()
                .maximumSize(MOST_OFFERS)
                .expireAfterWrite(settings.offerMemory())
                .executor(Executors.newVirtualThreadPerTaskExecutor())
                .buildAsync(store::findOffer);
    }

    public Optional<OpenOffer> find(UUID offerId) {
        return offers.get(offerId).join();
    }

    public void forget(UUID offerId) {
        offers.synchronous().invalidate(offerId);
    }
}
