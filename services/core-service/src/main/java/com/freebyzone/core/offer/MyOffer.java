package com.freebyzone.core.offer;

import java.util.UUID;

public record MyOffer(OfferView offer, UUID roomId, Integer pin, boolean keepOrder, int claimed, int used) {
}
