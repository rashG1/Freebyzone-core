package com.freebyzone.core.common;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class ConfirmedSender {

    private final RabbitTemplate rabbit;

    public ConfirmedSender(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void send(String exchange, String route, Object message, Duration waitAtMost) {
        CorrelationData sent = new CorrelationData(UUID.randomUUID().toString());
        rabbit.convertAndSend(exchange, route, message, sent);
        if (!isSafe(sent, waitAtMost)) {
            throw new AmqpException("RabbitMQ did not keep a message for " + route);
        }
    }

    private static boolean isSafe(CorrelationData sent, Duration waitAtMost) {
        try {
            return sent.getFuture().get(waitAtMost.toMillis(), TimeUnit.MILLISECONDS).ack() && sent.getReturned() == null;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        } catch (ExecutionException | TimeoutException ex) {
            return false;
        }
    }
}
