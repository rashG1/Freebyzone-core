package com.freebyzone.core.shop;

import com.freebyzone.core.common.CurrentUser;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shops")
public class ShopController {

    private final ShopService shops;

    public ShopController(ShopService shops) {
        this.shops = shops;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ShopView apply(@CurrentUser UUID userId, @Valid @RequestBody ShopDetails details) {
        return shops.apply(userId, details);
    }

    @GetMapping("/mine")
    ShopView mine(@CurrentUser UUID userId) {
        return shops.mine(userId);
    }

    @PutMapping("/mine")
    ShopView change(@CurrentUser UUID userId, @Valid @RequestBody ShopDetails details) {
        return shops.change(userId, details);
    }

    @GetMapping("/{shopId}")
    PublicShop show(@PathVariable UUID shopId) {
        return shops.show(shopId);
    }
}
