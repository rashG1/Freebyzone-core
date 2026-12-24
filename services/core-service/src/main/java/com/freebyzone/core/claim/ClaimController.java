package com.freebyzone.core.claim;

import com.freebyzone.core.claim.ClaimAnswer.State;
import com.freebyzone.core.common.CurrentUser;
import com.freebyzone.core.common.ListPage;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claims;

    public ClaimController(ClaimService claims) {
        this.claims = claims;
    }

    @PostMapping
    ResponseEntity<ClaimAnswer> claim(@CurrentUser UUID userId, @Valid @RequestBody ClaimRequest request) {
        ClaimAnswer answer = claims.claim(userId, request.offerId());
        return ResponseEntity.status(answer.state() == State.PENDING ? HttpStatus.ACCEPTED : HttpStatus.OK).body(answer);
    }

    @GetMapping
    ListPage<ClaimView> mine(@CurrentUser UUID userId, @RequestParam(defaultValue = "0") int page) {
        return claims.mine(userId, page);
    }

    @GetMapping("/{offerId}")
    ClaimAnswer status(@CurrentUser UUID userId, @PathVariable UUID offerId) {
        return claims.status(userId, offerId);
    }

    @PostMapping("/{offerId}/confirm")
    ClaimAnswer confirmPrize(@CurrentUser UUID userId, @PathVariable UUID offerId) {
        return claims.confirmPrize(userId, offerId);
    }
}
