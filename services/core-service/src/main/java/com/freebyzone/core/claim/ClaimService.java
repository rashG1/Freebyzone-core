package com.freebyzone.core.claim;

import com.freebyzone.core.claim.ClaimAnswer.State;
import com.freebyzone.core.common.ApiException;
import com.freebyzone.core.common.ListPage;
import com.freebyzone.core.common.ListSettings;
import com.freebyzone.core.common.RateLimiter;
import com.freebyzone.core.offer.ClaimMode;
import com.freebyzone.core.offer.OfferKind;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ClaimService {

    private static final Logger log = LoggerFactory.getLogger(ClaimService.class);
    private static final int TRIES = 3;

    private final ClaimStore store;
    private final ClaimMemory memory;
    private final ClaimQueues queues;
    private final OpenOffers offers;
    private final DirectSlots slots;
    private final RateLimiter limiter;
    private final ClaimSettings settings;
    private final ListSettings lists;

    public ClaimService(ClaimStore store, ClaimMemory memory, ClaimQueues queues, OpenOffers offers, DirectSlots slots,
                        RateLimiter limiter, ClaimSettings settings, ListSettings lists) {
        this.store = store;
        this.memory = memory;
        this.queues = queues;
        this.offers = offers;
        this.slots = slots;
        this.limiter = limiter;
        this.settings = settings;
        this.lists = lists;
    }

    public ClaimAnswer claim(UUID userId, UUID offerId) {
        limiter.check("claims", userId, settings.perMinute());
        OpenOffer offer = offers.find(offerId).orElseThrow(ClaimService::notFound);
        Optional<ClaimAnswer> known = known(userId, offerId);
        if (known.isPresent()) {
            return known.get();
        }
        ClaimJob job = new ClaimJob(offerId, userId, Instant.now());
        Optional<Refusal> refusal = offer.refusalAt(job.requestedAt());
        if (refusal.isPresent()) {
            return savedOrRefused(userId, offerId, refusal.get());
        }
        if (offer.mode() == ClaimMode.QUEUED) {
            return leaveForWorker(job, offer.mode());
        }
        return slots.tryNow(() -> saveNow(job)).orElseGet(() -> leaveForWorker(job, offer.mode()));
    }

    public void finish(ClaimJob job) {
        if (!memory.isSoldOut(job.offerId())) {
            save(job);
        }
        memory.clearWaiting(job);
    }

    public ClaimAnswer status(UUID userId, UUID offerId) {
        return known(userId, offerId)
                .or(() -> saved(userId, offerId))
                .or(() -> store.whyNot(new ClaimJob(offerId, userId, Instant.now())).map(ClaimAnswer::refused))
                .orElseGet(ClaimAnswer::none);
    }

    public ListPage<ClaimView> mine(UUID userId, int page) {
        return store.list(userId, lists.page(page));
    }

    public ClaimAnswer confirmPrize(UUID userId, UUID offerId) {
        if (!withFreshCode(() -> store.confirmPrize(userId, offerId))) {
            throw ApiException.conflict("There is no prize to confirm, or the time to confirm it has ended.");
        }
        return status(userId, offerId);
    }

    private Optional<ClaimAnswer> known(UUID userId, UUID offerId) {
        return memory.recall(userId, offerId).map(answer -> answer.state() == State.REFUSED
                ? savedOrRefused(userId, offerId, answer.reason())
                : answer);
    }

    private Optional<ClaimAnswer> saved(UUID userId, UUID offerId) {
        return store.find(userId, offerId).map(ClaimAnswer::saved);
    }

    private ClaimAnswer savedOrRefused(UUID userId, UUID offerId, Refusal reason) {
        return saved(userId, offerId).orElseGet(() -> ClaimAnswer.refused(reason));
    }

    private ClaimAnswer saveNow(ClaimJob job) {
        return save(job).map(ClaimAnswer::refused)
                .or(() -> saved(job.userId(), job.offerId()))
                .orElseGet(ClaimAnswer::none);
    }

    private ClaimAnswer leaveForWorker(ClaimJob job, ClaimMode mode) {
        memory.markWaiting(job);
        try {
            queues.send(job, mode);
            return ClaimAnswer.pending();
        } catch (AmqpException ex) {
            log.warn("A claim job was not sent: {}", ex.getMessage());
            memory.clearWaiting(job);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Many people are here right now. Please try again.");
        }
    }

    private Optional<Refusal> save(ClaimJob job) {
        for (int i = 0; i < TRIES; i++) {
            Optional<OpenOffer> offer = offers.find(job.offerId());
            if (offer.isEmpty()) {
                return Optional.of(Refusal.REMOVED);
            }
            OfferKind kind = offer.get().kind();
            if (withFreshCode(() -> store.save(job, kind)) || store.exists(job.userId(), job.offerId())) {
                return Optional.empty();
            }
            Optional<Refusal> reason = store.whyNot(job);
            if (reason.isPresent()) {
                reason.filter(why -> why == Refusal.SOLD_OUT).ifPresent(why -> memory.markSoldOut(job.offerId()));
                return reason;
            }
            offers.forget(job.offerId());
        }
        throw new IllegalStateException("The claim could not be saved for offer " + job.offerId());
    }

    private static boolean withFreshCode(Attempt attempt) {
        try {
            return attempt.run();
        } catch (DuplicateKeyException ex) {
            return false;
        }
    }

    private static ApiException notFound() {
        return ApiException.notFound("This offer was not found.");
    }

    private interface Attempt {
        boolean run();
    }
}
