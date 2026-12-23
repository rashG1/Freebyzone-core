package com.freebyzone.core.event;

import java.util.UUID;

record WaitingEvent(long id, UUID eventId, String type, String body) {
}
