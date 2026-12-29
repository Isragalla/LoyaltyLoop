package com.loyaltyloop.notification.messaging;

import com.loyaltyloop.notification.dto.RewardCreatedEvent;
import com.loyaltyloop.notification.entity.Notification;
import com.loyaltyloop.notification.repository.NotificationRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RewardNotificationListener {

    private final NotificationRepository notificationRepository;

    public RewardNotificationListener(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @RabbitListener(queues = "notification.reward.created")
    public void handleRewardCreated(RewardCreatedEvent event) {

        Notification notification = new Notification();

        notification.setCustomerId(event.customerId());
        notification.setType("REWARD");
        notification.setMessage(
                "Congratulations! You earned a reward: "
                        + event.description()
        );
        notification.setStatus("UNREAD");

        notificationRepository.save(notification);

        System.out.println(
                "Notification saved for customer: " + event.customerId()
        );
    }
}