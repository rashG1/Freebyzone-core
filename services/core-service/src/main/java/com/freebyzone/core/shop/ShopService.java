package com.freebyzone.core.shop;

import com.freebyzone.core.admin.AdminLog;
import com.freebyzone.core.admin.Decision;
import com.freebyzone.core.admin.DecisionRequest;
import com.freebyzone.core.common.ApiException;
import com.freebyzone.core.common.ListPage;
import com.freebyzone.core.common.ListSettings;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShopService {

    private final ShopRepository shops;
    private final AdminLog adminLog;
    private final ApplicationEventPublisher events;
    private final ListSettings lists;

    public ShopService(ShopRepository shops, AdminLog adminLog, ApplicationEventPublisher events, ListSettings lists) {
        this.shops = shops;
        this.adminLog = adminLog;
        this.events = events;
        this.lists = lists;
    }

    @Transactional
    public ShopView apply(UUID ownerId, ShopDetails details) {
        if (shops.findByOwnerIdAndStatusNot(ownerId, ShopStatus.DELETED).isPresent()) {
            throw ApiException.conflict("You already have a shop.");
        }
        return ShopView.from(shops.saveAndFlush(new Shop(ownerId, details)));
    }

    @Transactional(readOnly = true)
    public ShopView mine(UUID ownerId) {
        return ShopView.from(shopOf(ownerId));
    }

    @Transactional
    public ShopView change(UUID ownerId, ShopDetails details) {
        Shop shop = shopOf(ownerId);
        shop.change(details);
        return ShopView.from(shop);
    }

    @Transactional(readOnly = true)
    public PublicShop show(UUID shopId) {
        return shops.findByIdAndStatus(shopId, ShopStatus.APPROVED)
                .map(PublicShop::from)
                .orElseThrow(ShopService::notFound);
    }

    @Transactional(readOnly = true)
    public ListPage<ShopView> list(ShopStatus status, int page) {
        return ListPage.of(shops.findByStatusOrderByCreatedAt(status, lists.page(page)), ShopView::from);
    }

    @Transactional
    public ShopView decide(UUID adminId, UUID shopId, DecisionRequest request) {
        String note = request.checkedNote();
        Shop shop = shops.findByIdAndStatusNot(shopId, ShopStatus.DELETED).orElseThrow(ShopService::notFound);
        shop.decide(request.decision(), note);
        adminLog.save(adminId, "SHOP_" + request.decision(), shopId, note);
        if (request.decision() == Decision.APPROVE) {
            events.publishEvent(new ShopApproved(shop.getId(), shop.getOwnerId()));
        }
        return ShopView.from(shop);
    }

    @Transactional
    public void delete(UUID adminId, UUID shopId) {
        Shop shop = shops.findByIdAndStatusNot(shopId, ShopStatus.DELETED).orElseThrow(ShopService::notFound);
        adminLog.save(adminId, "SHOP_DELETE", shopId, shop.getName());
        remove(shop);
    }

    @Transactional
    public void deleteShopOf(UUID ownerId) {
        shops.findByOwnerIdAndStatusNot(ownerId, ShopStatus.DELETED).ifPresent(this::remove);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Shop lockApprovedShopOf(UUID ownerId) {
        return shops.lockByOwner(ownerId, ShopStatus.APPROVED).orElseThrow(ShopService::notApproved);
    }

    @Transactional(readOnly = true)
    public Shop approvedShopOf(UUID ownerId) {
        return shops.findByOwnerIdAndStatusNot(ownerId, ShopStatus.DELETED)
                .filter(shop -> shop.getStatus() == ShopStatus.APPROVED)
                .orElseThrow(ShopService::notApproved);
    }

    private void remove(Shop shop) {
        shop.delete();
        events.publishEvent(new ShopRemoved(shop.getId(), shop.getOwnerId()));
    }

    private Shop shopOf(UUID ownerId) {
        return shops.findByOwnerIdAndStatusNot(ownerId, ShopStatus.DELETED)
                .orElseThrow(() -> ApiException.notFound("You don't have a shop yet."));
    }

    private static ApiException notApproved() {
        return ApiException.forbidden("You need an approved shop to do this.");
    }

    private static ApiException notFound() {
        return ApiException.notFound("This shop was not found.");
    }
}
