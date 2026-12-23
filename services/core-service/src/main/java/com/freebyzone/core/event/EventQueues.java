package com.freebyzone.core.event;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class EventQueues {

    public static final String USERS = "core.users";

    private static final String USER_DELETED = "user.deleted";
    private static final String FAILED = "core.failed-events";

    @Bean
    Declarables eventQueueList(EventSettings settings) {
        TopicExchange events = new TopicExchange(settings.exchange());
        Queue users = QueueBuilder.durable(USERS)
                .quorum()
                .singleActiveConsumer()
                .deadLetterExchange("")
                .deadLetterRoutingKey(FAILED)
                .build();
        Queue failed = QueueBuilder.durable(FAILED).quorum().build();
        Binding deletedUsers = BindingBuilder.bind(users).to(events).with(USER_DELETED);
        return new Declarables(events, users, failed, deletedUsers);
    }
}
