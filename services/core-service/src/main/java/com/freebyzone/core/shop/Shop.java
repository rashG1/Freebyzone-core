package com.freebyzone.core.shop;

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
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shops")
public class Shop {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID ownerId;
    private String name;
    private String about;
    private String place;
    private String phone;

    @Enumerated(EnumType.STRING)
    private ShopStatus status;

    private String reviewNote;
    private Instant createdAt;
    private Instant updatedAt;

    @Version
    private long version;

    protected Shop() {
    }

    public Shop(UUID ownerId, ShopDetails details) {
        this.ownerId = ownerId;
        this.status = ShopStatus.PENDING;
        this.createdAt = Instant.now();
        fill(details);
    }

    public void change(ShopDetails details) {
        if (status == ShopStatus.SUSPENDED) {
            throw ApiException.conflict("This shop is suspended, so it can't be changed.");
        }
        if (status == ShopStatus.APPROVED && !name.equals(details.name())) {
            throw ApiException.conflict("The name of an approved shop can't be changed. Ask an admin.");
        }
        if (status == ShopStatus.REFUSED) {
            status = ShopStatus.PENDING;
        }
        fill(details);
    }

    public void decide(Decision decision, String note) {
        status = switch (decision) {
            case APPROVE -> move(ShopStatus.PENDING, ShopStatus.APPROVED);
            case REFUSE -> move(ShopStatus.PENDING, ShopStatus.REFUSED);
            case SUSPEND -> move(ShopStatus.APPROVED, ShopStatus.SUSPENDED);
            case RESTORE -> move(ShopStatus.SUSPENDED, ShopStatus.APPROVED);
        };
        reviewNote = note;
        updatedAt = Instant.now();
    }

    public void delete() {
        status = ShopStatus.DELETED;
        updatedAt = Instant.now();
    }

    private ShopStatus move(ShopStatus from, ShopStatus to) {
        if (status != from) {
            throw ApiException.conflict("This can't be done, because the shop is now " + status.name().toLowerCase() + ".");
        }
        return to;
    }

    private void fill(ShopDetails details) {
        name = details.name();
        about = details.about();
        place = details.place();
        phone = details.phone();
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }

    public String getAbout() {
        return about;
    }

    public String getPlace() {
        return place;
    }

    public String getPhone() {
        return phone;
    }

    public ShopStatus getStatus() {
        return status;
    }

    public String getReviewNote() {
        return reviewNote;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
