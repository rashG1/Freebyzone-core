package com.freebyzone.core.draw;

import com.freebyzone.core.offer.OfferSettings;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DrawService {

    private static final Logger log = LoggerFactory.getLogger(DrawService.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int SEED_BYTES = 32;

    private final DrawStore draws;
    private final DrawSettings settings;
    private final OfferSettings offerSettings;

    public DrawService(DrawStore draws, DrawSettings settings, OfferSettings offerSettings) {
        this.draws = draws;
        this.settings = settings;
        this.offerSettings = offerSettings;
    }

    @Transactional
    public boolean publishNextEntryList() {
        Optional<UUID> closed = draws.lockClosedBefore(Instant.now().minus(settings.waitForLastEntries()));
        closed.ifPresent(offerId -> {
            draws.publishEntryList(offerId);
            log.info("Entry list published for draw {}", offerId);
        });
        return closed.isPresent();
    }

    @Transactional
    public boolean pickNextWinners() {
        Instant now = Instant.now();
        Optional<UUID> ready = draws.lockReadyAt(now);
        ready.ifPresent(offerId -> {
            draws.pickWinners(offerId, newSeed(), settings.standbyPerPrize(), now, confirmBy(now));
            log.info("Winners picked for draw {}", offerId);
        });
        return ready.isPresent();
    }

    @Transactional
    public boolean passOnNextMissedPrizes() {
        Instant now = Instant.now();
        Optional<UUID> missed = draws.lockWithMissedPrizes(now);
        missed.ifPresent(offerId -> draws.passOnMissedPrizes(offerId, now, confirmBy(now)));
        return missed.isPresent();
    }

    private Instant confirmBy(Instant now) {
        return now.plus(offerSettings.winnerConfirms());
    }

    private static String newSeed() {
        byte[] seed = new byte[SEED_BYTES];
        RANDOM.nextBytes(seed);
        return HexFormat.of().formatHex(seed);
    }
}
