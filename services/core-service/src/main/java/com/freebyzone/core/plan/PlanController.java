package com.freebyzone.core.plan;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/plans")
public class PlanController {

    private final PlanSettings settings;

    public PlanController(PlanSettings settings) {
        this.settings = settings;
    }

    @GetMapping
    Map<String, Plan> plans() {
        return settings.plans();
    }
}
