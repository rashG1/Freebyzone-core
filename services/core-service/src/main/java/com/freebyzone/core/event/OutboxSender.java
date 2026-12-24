package com.freebyzone.core.event;

import com.freebyzone.core.common.ConfirmedSender;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxSender {

    private static final Logger log = LoggerFactory.getLogger(OutboxSender.class);

    private final Outbox outbox;
    private final ConfirmedSender sender;
    private final EventSettings settings;

    public OutboxSender(Outbox outbox, ConfirmedSender sender, EventSettings settings) {
        this.outbox = outbox;
        this.sender = sender;
        this.settings = settings;
    }

    @Scheduled(fixedDelayString = "${freebyzone.events.send-every}")
    @Transactional
    public void sendWaiting() {
        if (!outbox.lock()) {
            return;
        }
        try {
            for (WaitingEvent event : outbox.next(settings.batchSize())) {
                sender.publish(settings.exchange(), event.type(), message(event), settings.confirmTimeout());
                outbox.sent(event);
            }
        } catch (AmqpException ex) {
            log.warn("Events are waiting, because RabbitMQ did not accept them: {}", ex.getMessage());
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
