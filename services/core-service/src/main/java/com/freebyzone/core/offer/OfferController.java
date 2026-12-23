package com.freebyzone.core.offer;

import com.freebyzone.core.common.CurrentUser;
import com.freebyzone.core.common.ListPage;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OfferController {

    private final OfferService offers;

    public OfferController(OfferService offers) {
        this.offers = offers;
    }

    @GetMapping("/api/offers")
    ListPage<OfferView> list(@Valid OfferFilter filter, @RequestParam(defaultValue = "0") int page) {
        return offers.list(filter, page);
    }

    @GetMapping("/api/offers/{offerId}")
    OfferView show(@PathVariable UUID offerId) {
        return offers.show(offerId);
    }

    @GetMapping("/api/offers/places")
    List<OfferPlace> places(@CurrentUser UUID userId) {
        return offers.places(userId);
    }

    @GetMapping("/api/offers/mine")
    ListPage<MyOffer> mine(@CurrentUser UUID userId, @RequestParam(defaultValue = "0") int page) {
        return offers.mine(userId, page);
    }

    @GetMapping("/api/offers/mine/{offerId}")
    MyOffer mine(@CurrentUser UUID userId, @PathVariable UUID offerId) {
        return offers.mine(userId, offerId);
    }

    @PostMapping("/api/offers")
    @ResponseStatus(HttpStatus.CREATED)
    MyOffer create(@CurrentUser UUID userId, @Valid @RequestBody NewOffer request) {
        return offers.create(userId, request);
    }

    @PutMapping("/api/offers/{offerId}")
    MyOffer change(@CurrentUser UUID userId, @PathVariable UUID offerId, @Valid @RequestBody OfferDetails details) {
        return offers.change(userId, offerId, details);
    }

    @DeleteMapping("/api/offers/{offerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@CurrentUser UUID userId, @PathVariable UUID offerId) {
        offers.remove(userId, offerId);
    }

    @DeleteMapping("/api/admin/offers/{offerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeByAdmin(@CurrentUser UUID adminId, @PathVariable UUID offerId) {
        offers.removeByAdmin(adminId, offerId);
    }
}
