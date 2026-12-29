package com.loyaltyloop.loyalty.service;

import com.loyaltyloop.loyalty.config.RabbitMQConfig;
import com.loyaltyloop.loyalty.event.RewardCreatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class RewardEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public RewardEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishRewardCreated(RewardCreatedEvent event) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                event
        );

        System.out.println("Reward event sent to RabbitMQ: " + event);
    }
}