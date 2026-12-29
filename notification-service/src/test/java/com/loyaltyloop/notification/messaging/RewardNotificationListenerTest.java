package com.loyaltyloop.notification.messaging;

import com.loyaltyloop.notification.config.RabbitMQConfig;
import com.loyaltyloop.notification.dto.RewardCreatedEvent;
import com.loyaltyloop.notification.entity.Notification;
import com.loyaltyloop.notification.repository.NotificationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RewardNotificationListenerTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private RewardNotificationListener listener;

    // TEST 1 : Vérifier la sauvegarde d'une notification
    @Test
    void shouldSaveRewardNotificationSuccessfully() {

        RewardCreatedEvent event = new RewardCreatedEvent(
                50L,
                5L,
                1L,
                1L,
                "Un cafe gratuit"
        );

        ArgumentCaptor<Notification> captor =
                ArgumentCaptor.forClass(Notification.class);

        listener.handleRewardCreated(event);

        verify(notificationRepository).save(captor.capture());

        Notification savedNotification = captor.getValue();

        assertEquals(5L, savedNotification.getCustomerId());
        assertEquals("REWARD", savedNotification.getType());

        assertEquals(
                "Congratulations! You earned a reward: Un cafe gratuit",
                savedNotification.getMessage()
        );

        assertEquals("UNREAD", savedNotification.getStatus());
    }

    // TEST 2 : Vérifier que chaque événement crée une notification distincte
    @Test
    void shouldSaveSeparateNotificationsForDifferentEvents() {

        RewardCreatedEvent firstEvent = new RewardCreatedEvent(
                50L, 5L, 1L, 1L, "Un cafe gratuit"
        );

        RewardCreatedEvent secondEvent = new RewardCreatedEvent(
                51L, 6L, 1L, 2L, "Une reduction de 10%"
        );

        ArgumentCaptor<Notification> captor =
                ArgumentCaptor.forClass(Notification.class);

        listener.handleRewardCreated(firstEvent);
        listener.handleRewardCreated(secondEvent);

        verify(notificationRepository, times(2))
                .save(captor.capture());

        assertEquals(2, captor.getAllValues().size());

        assertEquals(
                5L,
                captor.getAllValues().get(0).getCustomerId()
        );

        assertEquals(
                6L,
                captor.getAllValues().get(1).getCustomerId()
        );

        assertTrue(
                captor.getAllValues().get(1).getMessage()
                        .contains("Une reduction de 10%")
        );
    }

    // TEST 3 : Vérifier la configuration RabbitMQ
    @Test
    void shouldConfigureRewardQueueAndJsonConverter() {

        RabbitMQConfig config = new RabbitMQConfig();

        Queue queue = config.rewardCreatedQueue();

        assertEquals(
                "notification.reward.created",
                queue.getName()
        );

        assertTrue(queue.isDurable());
        assertFalse(queue.isExclusive());
        assertFalse(queue.isAutoDelete());

        MessageConverter converter =
                config.jacksonMessageConverter();

        assertInstanceOf(
                JacksonJsonMessageConverter.class,
                converter
        );
    }
}