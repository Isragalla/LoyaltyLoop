
package com.loyaltyloop.loyalty.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "loyalty.events";
    public static final String QUEUE = "notification.reward.created";
    public static final String ROUTING_KEY = "reward.created";

    @Bean
    public TopicExchange loyaltyExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue rewardCreatedQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding rewardCreatedBinding(
            Queue rewardCreatedQueue,
            TopicExchange loyaltyExchange) {

        return BindingBuilder
                .bind(rewardCreatedQueue)
                .to(loyaltyExchange)
                .with(ROUTING_KEY);
    }

    // Convertit les objets Java en messages JSON pour RabbitMQ
    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
