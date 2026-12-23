package com.freebyzone.core.redemption;

import com.freebyzone.core.claim.ClaimCodes;
import com.freebyzone.core.common.ApiException;
import com.freebyzone.core.common.RateLimiter;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class RedemptionService {

    private final RedemptionStore store;
    private final RedemptionSettings settings;
    private final RateLimiter limiter;

    public RedemptionService(RedemptionStore store, RedemptionSettings settings, RateLimiter limiter) {
        this.store = store;
        this.settings = settings;
        this.limiter = limiter;
    }

    public ScannedClaim check(UUID ownerId, String typed) {
        limiter.check("redemptions", ownerId, settings.perMinute());
        return find(ownerId, ClaimCodes.clean(typed));
    }

    public ScannedClaim use(UUID ownerId, String typed) {
        limiter.check("redemptions", ownerId, settings.perMinute());
        String code = ClaimCodes.clean(typed);
        boolean used = store.use(ownerId, code);
        ScannedClaim claim = find(ownerId, code);
        if (!used) {
            throw ApiException.conflict(switch (claim.status()) {
                case REDEEMED -> "This code was already used.";
                case CANCELLED -> "This claim was cancelled.";
                default -> "The time to use this offer has ended.";
            });
        }
        return claim;
    }

    public List<DayVisits> visits(UUID ownerId) {
        LocalDate today = LocalDate.now(settings.timeZone());
        LocalDate first = today.minusDays(settings.reportDays() - 1L);
        Map<LocalDate, Integer> visits = store
                .visitsSince(ownerId, first.atStartOfDay(settings.timeZone()).toInstant(), settings.timeZone()).stream()
                .collect(Collectors.toMap(DayVisits::day, DayVisits::visits));
        return first.datesUntil(today.plusDays(1)).map(day -> new DayVisits(day, visits.getOrDefault(day, 0))).toList();
    }

    private ScannedClaim find(UUID ownerId, String code) {
        return store.find(ownerId, code)
                .orElseThrow(() -> ApiException.notFound("This code was not found for your shop."));
    }
}
