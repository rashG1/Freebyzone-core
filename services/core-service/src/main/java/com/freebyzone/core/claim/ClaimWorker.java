package com.freebyzone.core.claim;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ClaimWorker {

    private final ClaimService claims;

    public ClaimWorker(ClaimService claims) {
        this.claims = claims;
    }

    @RabbitListener(queues = ClaimQueues.JOBS, concurrency = "${freebyzone.claims.job-workers}")
    public void anyOrder(ClaimJob job) {
        claims.finish(job);
    }

    @RabbitListener(queues = "#{@claimQueues.ordered()}", concurrency = "${freebyzone.claims.ordered-queues}")
    public void keepOrder(ClaimJob job) {
        claims.finish(job);
    }
}
