package com.freebyzone.core.redemption;

import com.freebyzone.core.common.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/redemptions")
public class RedemptionController {

    private final RedemptionService redemptions;

    public RedemptionController(RedemptionService redemptions) {
        this.redemptions = redemptions;
    }

    @PostMapping("/check")
    ScannedClaim check(@CurrentUser UUID userId, @Valid @RequestBody CodeRequest request) {
        return redemptions.check(userId, request.code());
    }

    @PostMapping
    ScannedClaim use(@CurrentUser UUID userId, @Valid @RequestBody CodeRequest request) {
        return redemptions.use(userId, request.code());
    }

    @GetMapping("/visits")
    List<DayVisits> visits(@CurrentUser UUID userId) {
        return redemptions.visits(userId);
    }
}
