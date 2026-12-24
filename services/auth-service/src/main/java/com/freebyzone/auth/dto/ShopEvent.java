package com.freebyzone.auth.dto;

import java.util.UUID;

public record ShopEvent(UUID shopId, UUID ownerId) {
}
