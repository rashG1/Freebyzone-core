package com.freebyzone.core.room;

import com.freebyzone.core.admin.Decision;
import com.freebyzone.core.common.ApiException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID shopId;
    private String link;
    private String name;
    private String about;

    @Enumerated(EnumType.STRING)
    private RoomColor color;

    private UUID bannerId;
    private String plan;
    private String requestedPlan;
    private Instant planEndsAt;

    @Enumerated(EnumType.STRING)
    private RoomStatus status;

    private String reviewNote;
    private Instant createdAt;
    private Instant updatedAt;

    @Version
    private long version;

    protected Room() {
    }

    public Room(UUID shopId, String requestedPlan, RoomDetails details) {
        this.shopId = shopId;
        this.requestedPlan = requestedPlan;
        this.status = RoomStatus.PENDING;
        this.link = details.link();
        this.createdAt = Instant.now();
        fill(details);
    }

    public void change(RoomDetails details) {
        checkNotSuspended();
        if (!link.equals(details.link())) {
            if (plan != null) {
                throw ApiException.conflict("The link of an approved room can't be changed.");
            }
            link = details.link();
        }
        fill(details);
    }

    public void askFor(String planCode) {
        checkNotSuspended();
        if (requestedPlan != null) {
            throw ApiException.conflict("A plan request for this room is already waiting.");
        }
        requestedPlan = planCode;
        if (status == RoomStatus.REFUSED) {
            status = RoomStatus.PENDING;
        }
        updatedAt = Instant.now();
    }

    public void approve(Duration planLasts) {
        checkRequested();
        Instant now = Instant.now();
        boolean renewed = requestedPlan.equals(plan) && planEndsAt.isAfter(now);
        planEndsAt = (renewed ? planEndsAt : now).plus(planLasts);
        plan = requestedPlan;
        requestedPlan = null;
        if (status == RoomStatus.PENDING) {
            status = RoomStatus.ACTIVE;
        }
        note(null);
    }

    public void refuse(String reason) {
        checkRequested();
        requestedPlan = null;
        if (status == RoomStatus.PENDING) {
            status = RoomStatus.REFUSED;
        }
        note(reason);
    }

    public void suspend(String reason) {
        move(RoomStatus.ACTIVE, RoomStatus.SUSPENDED, Decision.SUSPEND);
        note(reason);
    }

    public void restore() {
        move(RoomStatus.SUSPENDED, RoomStatus.ACTIVE, Decision.RESTORE);
        note(null);
    }

    public void delete() {
        status = RoomStatus.DELETED;
        requestedPlan = null;
        bannerId = null;
        updatedAt = Instant.now();
    }

    public void useBanner(UUID imageId) {
        bannerId = imageId;
        updatedAt = Instant.now();
    }

    public boolean isOpen(Instant now) {
        return status == RoomStatus.ACTIVE && planEndsAt.isAfter(now);
    }

    public String planForLimits() {
        return plan != null ? plan : requestedPlan;
    }

    private void checkRequested() {
        if (requestedPlan == null) {
            throw ApiException.conflict("This room has no request to answer.");
        }
    }

    private void checkNotSuspended() {
        if (status == RoomStatus.SUSPENDED) {
            throw ApiException.conflict("This room is suspended, so it can't be changed.");
        }
    }

    private void move(RoomStatus from, RoomStatus to, Decision decision) {
        if (status != from) {
            throw ApiException.conflict("You can't %s a room that is %s.".formatted(
                    decision.name().toLowerCase(Locale.ROOT), status.name().toLowerCase(Locale.ROOT)));
        }
        status = to;
    }

    private void note(String text) {
        reviewNote = text;
        updatedAt = Instant.now();
    }

    private void fill(RoomDetails details) {
        name = details.name();
        about = details.about();
        color = details.color();
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getShopId() {
        return shopId;
    }

    public String getLink() {
        return link;
    }

    public String getName() {
        return name;
    }

    public String getAbout() {
        return about;
    }

    public RoomColor getColor() {
        return color;
    }

    public UUID getBannerId() {
        return bannerId;
    }

    public String getPlan() {
        return plan;
    }

    public String getRequestedPlan() {
        return requestedPlan;
    }

    public Instant getPlanEndsAt() {
        return planEndsAt;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public String getReviewNote() {
        return reviewNote;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
