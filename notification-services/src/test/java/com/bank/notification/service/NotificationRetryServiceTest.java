package com.bank.notification.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bank.notification.entity.NotificationEntity;
import com.bank.notification.enums.NotificationStatus;
import com.bank.notification.repository.NotificationDeliveryAttemptRepository;
import com.bank.notification.repository.NotificationRepository;

@ExtendWith(MockitoExtension.class)
class NotificationRetryServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationDeliveryAttemptRepository attemptRepository;

    @Mock
    private NotificationDeliveryService deliveryService;

    private NotificationRetryService retryService;

    private NotificationEntity notification;

    @BeforeEach
    void setup() {

        retryService = new NotificationRetryService(
                notificationRepository,
                attemptRepository,
                deliveryService,
                3
        );

        notification = new NotificationEntity();

        notification.setNotificationId("notification-1001");
        notification.setDeliveryStatus(NotificationStatus.FAILED);
        notification.setNextRetryAt(Instant.now().minusSeconds(60));
    }

    @Test
    void shouldRetryFailedNotificationWhenDue() {

        when(notificationRepository
                .findTop20ByDeliveryStatusAndNextRetryAtLessThanEqualOrderByNextRetryAtAsc(
                        eq(NotificationStatus.FAILED),
                        any(Instant.class)))
                .thenReturn(List.of(notification));

        when(attemptRepository.countByNotificationId("notification-1001"))
                .thenReturn(1L);

        retryService.retryFailedNotifications();

        verify(deliveryService)
                .deliverNotification("notification-1001");
    }

    @Test
    void shouldNotRetryWhenMaximumAttemptsReached() {

        when(notificationRepository
                .findTop20ByDeliveryStatusAndNextRetryAtLessThanEqualOrderByNextRetryAtAsc(
                        eq(NotificationStatus.FAILED),
                        any(Instant.class)))
                .thenReturn(List.of(notification));

        when(attemptRepository.countByNotificationId("notification-1001"))
                .thenReturn(3L);

        retryService.retryFailedNotifications();

        verify(deliveryService, never())
                .deliverNotification(anyString());
    }

    @Test
    void shouldNotRetryWhenNoNotificationsAreDue() {

        when(notificationRepository
                .findTop20ByDeliveryStatusAndNextRetryAtLessThanEqualOrderByNextRetryAtAsc(
                        eq(NotificationStatus.FAILED),
                        any(Instant.class)))
                .thenReturn(List.of());

        retryService.retryFailedNotifications();

        verifyNoInteractions(deliveryService);
    }

    @Test
    void shouldContinueWhenDeliveryThrowsException() {

        when(notificationRepository
                .findTop20ByDeliveryStatusAndNextRetryAtLessThanEqualOrderByNextRetryAtAsc(
                        eq(NotificationStatus.FAILED),
                        any(Instant.class)))
                .thenReturn(List.of(notification));

        when(attemptRepository.countByNotificationId("notification-1001"))
                .thenReturn(1L);

        doThrow(new RuntimeException("Simulated failure"))
                .when(deliveryService)
                .deliverNotification("notification-1001");

        assertDoesNotThrow(() ->
                retryService.retryFailedNotifications());

        verify(deliveryService)
                .deliverNotification("notification-1001");
    }
}