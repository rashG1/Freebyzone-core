package com.freebyzone.core.offer;

import com.freebyzone.core.common.ApiException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@DynamicUpdate
@Table(name = "offers")
public class Offer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID shopId;
    private UUID roomId;

    @Enumerated(EnumType.STRING)
    private OfferKind kind;

    @Enumerated(EnumType.STRING)
    private ClaimMode mode;

    @Enumerated(EnumType.STRING)
    private OfferCategory category;

    private String title;
    private String about;
    private String conditions;
    private Integer stock;

    private Integer remaining;

    private Instant opensAt;
    private Instant closesAt;
    private Instant resultsAt;
    private Instant useUntil;
    private UUID imageId;
    private Integer pin;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant removedAt;

    @Version
    private long version;

    protected Offer() {
    }

    public Offer(UUID shopId, UUID roomId, OfferDetails details, Instant now) {
        this.shopId = shopId;
        this.roomId = roomId;
        this.remaining = details.stock();
        this.createdAt = now;
        fill(details, now);
    }

    public void replace(OfferDetails details, Instant now) {
        fill(details, now);
        remaining = stock;
    }

    public int extend(OfferDetails details, Instant now) {
        if (!closesAt.isAfter(now)) {
            throw ApiException.conflict("This offer has closed, so it can't be changed.");
        }
        checkOnlyMore(details);
        int added = stock == null ? 0 : details.stock() - stock;
        fill(details, now);
        return added;
    }

    public void remove(Instant now) {
        removedAt = now;
        updatedAt = now;
        pin = null;
    }

    public boolean opensAfter(Instant time) {
        return opensAt.isAfter(time);
    }

    private void checkOnlyMore(OfferDetails details) {
        boolean sameOffer = kind == details.kind()
                && mode == details.mode()
                && title.equals(details.title())
                && about.equals(details.about())
                && conditions.equals(details.conditions())
                && same(opensAt, details.opensAt());
        boolean notLess = (stock == null || details.stock() >= stock)
                && !minute(details.closesAt()).isBefore(minute(closesAt))
                && !minute(details.useUntil()).isBefore(minute(useUntil))
                && (resultsAt == null || !minute(details.resultsAt()).isBefore(minute(resultsAt)));
        if (!sameOffer || !notLess) {
            throw ApiException.conflict("This offer is live. You can add items or time, but not change or reduce it.");
        }
    }

    private void fill(OfferDetails details, Instant now) {
        kind = details.kind();
        mode = details.mode();
        category = details.category();
        title = details.title();
        about = details.about();
        conditions = details.conditions();
        stock = details.stock();
        opensAt = details.opensAt();
        closesAt = details.closesAt();
        resultsAt = details.resultsAt();
        useUntil = details.useUntil();
        imageId = details.imageId();
        pin = details.pin();
        updatedAt = now;
    }

    private static boolean same(Instant first, Instant second) {
        return Objects.equals(minute(first), minute(second));
    }

    private static Instant minute(Instant time) {
        return time.truncatedTo(ChronoUnit.MINUTES);
    }

    public UUID getId() {
        return id;
    }

    public UUID getShopId() {
        return shopId;
    }

    public UUID getRoomId() {
        return roomId;
    }

    public OfferKind getKind() {
        return kind;
    }

    public Instant getOpensAt() {
        return opensAt;
    }

    public Integer getPin() {
        return pin;
    }

    public String getTitle() {
        return title;
    }
}
