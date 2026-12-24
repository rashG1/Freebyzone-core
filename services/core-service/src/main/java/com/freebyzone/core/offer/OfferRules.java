package com.freebyzone.core.offer;

import com.freebyzone.core.common.ApiException;
import com.freebyzone.core.plan.Plan;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class OfferRules {

    private static final Duration CLOCK_DIFFERENCE = Duration.ofMinutes(5);

    private final OfferSettings settings;

    public OfferRules(OfferSettings settings) {
        this.settings = settings;
    }

    public void checkOpening(OfferDetails offer, Instant now) {
        check(!offer.opensAt().isBefore(now.minus(CLOCK_DIFFERENCE)), "Choose an opening time from now on.");
        check(!offer.opensAt().isAfter(now.plus(settings.planAhead())),
                "An offer can open at most %d days from now.".formatted(settings.planAhead().toDays()));
    }

    public void check(OfferDetails offer, OfferPlace place) {
        checkKind(offer);
        checkTimes(offer);
        checkPlan(offer, place.plan());
        check(offer.imageId() == null || place.images().contains(offer.imageId()),
                "Choose a picture from this room.");
        check(offer.pin() == null || place.roomId() != null, "Only offers in your own room can have a place.");
    }

    private void checkKind(OfferDetails offer) {
        boolean open = offer.kind() == OfferKind.OPEN;
        check(!open || offer.stock() == null, "An open offer has no item limit. Leave the number empty.");
        check(open || offer.stock() != null, "Enter how many items you give.");
        check(!offer.keepOrder() || offer.kind() == OfferKind.INSTANT, "Only claim now offers can keep the order.");
        check((offer.kind() == OfferKind.DRAW) == (offer.resultsAt() != null),
                "A draw needs a results time, and other offers don't have one.");
    }

    private void checkTimes(OfferDetails offer) {
        Instant closes = offer.closesAt();
        check(!closes.isBefore(offer.opensAt().plus(settings.shortestOpenTime())),
                "Keep the offer open for at least %d minutes.".formatted(settings.shortestOpenTime().toMinutes()));
        Instant earliestUse = closes;
        if (offer.kind() == OfferKind.DRAW) {
            check(!offer.resultsAt().isBefore(closes.plus(settings.resultsAfter()))
                            && !offer.resultsAt().isAfter(closes.plus(settings.resultsWithin())),
                    "Give the results between %d minutes and %d days after closing.".formatted(
                            settings.resultsAfter().toMinutes(), settings.resultsWithin().toDays()));
            earliestUse = offer.resultsAt().plus(settings.winnerConfirms());
        }
        check(!offer.useUntil().isBefore(earliestUse), offer.kind() == OfferKind.DRAW
                ? "Winners need at least %d hours after the results to confirm and use their prize.".formatted(
                        settings.winnerConfirms().toHours())
                : "People must be able to use the offer until it closes.");
        check(!offer.useUntil().isAfter(closes.plus(settings.longestUseTime())),
                "The last day to use it can be at most %d days after closing.".formatted(
                        settings.longestUseTime().toDays()));
    }

    private void checkPlan(OfferDetails offer, Plan plan) {
        check(offer.stock() == null || offer.stock() <= plan.itemsPerOffer(),
                "The %s plan allows %,d items in one offer.".formatted(plan.name(), plan.itemsPerOffer()));
        check(!offer.closesAt().isAfter(offer.opensAt().plus(Duration.ofDays(plan.daysPerOffer()))),
                "The %s plan allows an offer to stay open for %d days.".formatted(plan.name(), plan.daysPerOffer()));
        check(offer.pin() == null || offer.pin() <= plan.pinnedOffers(),
                "The %s plan has %d places at the top of a room.".formatted(plan.name(), plan.pinnedOffers()));
    }

    private static void check(boolean allowed, String message) {
        if (!allowed) {
            throw ApiException.badRequest(message);
        }
    }
}
