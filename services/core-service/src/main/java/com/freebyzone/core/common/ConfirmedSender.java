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

    public void sendToQueue(String queue, Object message, Duration waitAtMost) {
        if (!send("", queue, message, waitAtMost)) {
            throw new AmqpException("There is no queue " + queue);
        }
    }

    public void publish(String exchange, String type, Object message, Duration waitAtMost) {
        send(exchange, type, message, waitAtMost);
    }

    private boolean send(String exchange, String route, Object message, Duration waitAtMost) {
        CorrelationData sent = new CorrelationData(UUID.randomUUID().toString());
        rabbit.convertAndSend(exchange, route, message, sent);
        if (!isKept(sent, waitAtMost)) {
            throw new AmqpException("RabbitMQ did not keep the message for " + route);
        }
        return sent.getReturned() == null;
    }

    private static boolean isKept(CorrelationData sent, Duration waitAtMost) {
        try {
            return sent.getFuture().get(waitAtMost.toMillis(), TimeUnit.MILLISECONDS).ack();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        } catch (ExecutionException | TimeoutException ex) {
            return false;
        }
    }
}
