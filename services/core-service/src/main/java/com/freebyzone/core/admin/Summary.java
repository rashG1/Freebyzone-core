package com.freebyzone.core.admin;

public record Summary(
        int waitingShops,
        int waitingRooms,
        int approvedShops,
        int openRooms,
        int liveOffers,
        int claims,
        int visits
) {
}
