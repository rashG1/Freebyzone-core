package com.freebyzone.core.claim;

public enum Refusal {

    SOLD_OUT("Sold out. All items were claimed."),
    NOT_OPEN("This offer isn't open yet."),
    CLOSED("This offer has closed."),
    REMOVED("This offer is no longer available.");

    private final String message;

    Refusal(String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
