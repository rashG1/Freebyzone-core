package com.freebyzone.core.claim;

public record ClaimAnswer(State state, Refusal reason, String message, ClaimView claim) {

    public enum State {
        SAVED, PENDING, REFUSED, NONE
    }

    public static ClaimAnswer saved(ClaimView claim) {
        return new ClaimAnswer(State.SAVED, null, null, claim);
    }

    public static ClaimAnswer pending() {
        return new ClaimAnswer(State.PENDING, null, "Request received. Your answer is on the way.", null);
    }

    public static ClaimAnswer refused(Refusal reason) {
        return new ClaimAnswer(State.REFUSED, reason, reason.message(), null);
    }

    public static ClaimAnswer none() {
        return new ClaimAnswer(State.NONE, null, null, null);
    }
}
