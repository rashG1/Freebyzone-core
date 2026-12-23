package com.freebyzone.core.draw;

import java.util.function.BooleanSupplier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DrawJob {

    private final DrawService draws;

    public DrawJob(DrawService draws) {
        this.draws = draws;
    }

    @Scheduled(fixedDelayString = "${freebyzone.draws.check-every}")
    public void run() {
        repeat(draws::publishNextEntryList);
        repeat(draws::pickNextWinners);
        repeat(draws::passOnNextMissedPrizes);
    }

    private static void repeat(BooleanSupplier step) {
        boolean more = true;
        while (more) {
            more = step.getAsBoolean();
        }
    }
}
