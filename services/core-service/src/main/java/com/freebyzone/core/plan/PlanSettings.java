package com.freebyzone.core.plan;

import com.freebyzone.core.common.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "freebyzone")
public record PlanSettings(Map<String, @Valid Plan> plans) {

    public static final String FREE = "free";

    @AssertTrue(message = "a plan called 'free' without its own room is needed")
    boolean isFreePlanReady() {
        return plans != null && plans.containsKey(FREE) && !plans.get(FREE).ownRoom();
    }

    public Plan free() {
        return plans.get(FREE);
    }

    public Plan ofRoom(String code) {
        return plans.getOrDefault(code, free());
    }

    public Plan roomPlan(String code) {
        Plan plan = plans.get(code);
        if (plan == null || !plan.ownRoom()) {
            throw ApiException.badRequest("Choose one of the room plans.");
        }
        return plan;
    }

    public List<String> featuredCodes() {
        List<String> codes = plans.entrySet().stream()
                .filter(entry -> entry.getValue().featured())
                .map(Map.Entry::getKey)
                .toList();
        return codes.isEmpty() ? List.of("") : codes;
    }
}
