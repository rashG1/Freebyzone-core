package com.freebyzone.core.shop;

import com.freebyzone.core.admin.DecisionRequest;
import com.freebyzone.core.common.CurrentUser;
import com.freebyzone.core.common.ListPage;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/shops")
public class ShopAdminController {

    private final ShopService shops;

    public ShopAdminController(ShopService shops) {
        this.shops = shops;
    }

    @GetMapping
    ListPage<ShopView> list(@RequestParam(defaultValue = "PENDING") ShopStatus status,
                            @RequestParam(defaultValue = "0") int page) {
        return shops.list(status, page);
    }

    @PostMapping("/{shopId}/decision")
    ShopView decide(@CurrentUser UUID adminId, @PathVariable UUID shopId,
                    @Valid @RequestBody DecisionRequest request) {
        return shops.decide(adminId, shopId, request);
    }

    @DeleteMapping("/{shopId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@CurrentUser UUID adminId, @PathVariable UUID shopId) {
        shops.delete(adminId, shopId);
    }
}
