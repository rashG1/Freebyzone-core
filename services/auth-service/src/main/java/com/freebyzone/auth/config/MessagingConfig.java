package com.freebyzone.auth.config;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@EnableScheduling
public class MessagingConfig {

    public static final String SHOPS = "auth.shops";

    private static final String SHOP_EVENTS = "shop.*";
    private static final String FAILED = "auth.failed-events";

    @Bean
    MessageConverter jsonMessages(JsonMapper mapper) {
        return new JacksonJsonMessageConverter(mapper);
    }

    @Bean
    Declarables eventQueues(EventSettings settings) {
        TopicExchange events = new TopicExchange(settings.exchange());
        Queue shops = QueueBuilder.durable(SHOPS)
                .quorum()
                .singleActiveConsumer()
                .deadLetterExchange("")
                .deadLetterRoutingKey(FAILED)
                .build();
        return new Declarables(events, shops, QueueBuilder.durable(FAILED).quorum().build(),
                BindingBuilder.bind(shops).to(events).with(SHOP_EVENTS));
    }
}
