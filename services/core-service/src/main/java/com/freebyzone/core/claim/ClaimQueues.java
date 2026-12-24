package com.freebyzone.core.claim;

import com.freebyzone.core.common.ConfirmedSender;
import com.freebyzone.core.offer.ClaimMode;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class ClaimQueues {

    public static final String JOBS = "claims.jobs";

    private static final String ORDERED = "claims.ordered.";
    private static final String FAILED = "claims.failed";
    private static final String QUEUE_NAME_IS_THE_ROUTE = "";

    private final ClaimSettings settings;
    private final ConfirmedSender sender;

    public ClaimQueues(ClaimSettings settings, ConfirmedSender sender) {
        this.settings = settings;
        this.sender = sender;
    }

    public void send(ClaimJob job, ClaimMode mode) {
        String queue = mode == ClaimMode.QUEUED
                ? ORDERED + Math.floorMod(job.offerId().hashCode(), settings.orderedQueues())
                : JOBS;
        sender.sendToQueue(queue, job, settings.confirmTimeout());
    }

    public List<String> ordered() {
        return IntStream.range(0, settings.orderedQueues()).mapToObj(number -> ORDERED + number).toList();
    }

    @Bean
    Declarables claimQueueList() {
        List<Queue> ordered = ordered().stream().map(name -> jobs(name).singleActiveConsumer().build()).toList();
        Declarables all = new Declarables(ordered);
        all.getDeclarables().add(jobs(JOBS).build());
        all.getDeclarables().add(QueueBuilder.durable(FAILED).quorum().build());
        return all;
    }

    private QueueBuilder jobs(String name) {
        return QueueBuilder.durable(name)
                .quorum()
                .deliveryLimit(settings.jobTries())
                .maxLength(settings.waitingJobs())
                .overflow(QueueBuilder.Overflow.rejectPublish)
                .deadLetterExchange(QUEUE_NAME_IS_THE_ROUTE)
                .deadLetterRoutingKey(FAILED);
    }
}
