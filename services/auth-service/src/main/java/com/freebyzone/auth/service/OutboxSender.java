package com.freebyzone.auth.service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.freebyzone.auth.config.EventSettings;
import com.freebyzone.auth.repository.Outbox.WaitingEvent;
import com.freebyzone.auth.repository.Outbox;

@Component
public class OutboxSender {

    private static final Logger log = LoggerFactory.getLogger(OutboxSender.class);

    private final Outbox outbox;
    private final RabbitTemplate rabbit;
    private final EventSettings settings;

    public OutboxSender(Outbox outbox, RabbitTemplate rabbit, EventSettings settings) {
        this.outbox = outbox;
        this.rabbit = rabbit;
        this.settings = settings;
    }

    @Scheduled(fixedDelayString = "${freebyzone.events.send-every}")
    @Transactional
    public void sendWaiting() {
        if (!outbox.lock()) {
            return;
        }
        for (WaitingEvent event : outbox.next(settings.batchSize())) {
            if (!isKept(event)) {
                log.warn("Events are waiting, because RabbitMQ did not accept them");
                return;
            }
            outbox.remove(event);
        }
    }

    private boolean isKept(WaitingEvent event) {
        CorrelationData sent = new CorrelationData(event.eventId().toString());
        try {
            rabbit.send(settings.exchange(), event.type(), message(event), sent);
            return sent.getFuture().get(settings.confirmTimeout().toMillis(), TimeUnit.MILLISECONDS).ack();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        } catch (AmqpException | ExecutionException | TimeoutException ex) {
            return false;
        }
    }

    private static Message message(WaitingEvent event) {
        return MessageBuilder.withBody(event.body().getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setMessageId(event.eventId().toString())
                .setType(event.type())
                .build();
    }
}
