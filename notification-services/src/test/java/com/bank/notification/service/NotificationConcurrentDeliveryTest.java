package com.bank.notification.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.bank.notification.entity.NotificationEntity;
import com.bank.notification.enums.NotificationStatus;
import com.bank.notification.repository.NotificationDeliveryAttemptRepository;
import com.bank.notification.repository.NotificationRepository;

@SpringBootTest
@ActiveProfiles("test")
class NotificationConcurrentDeliveryTest {

    @Autowired
    private NotificationDeliveryService deliveryService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationDeliveryAttemptRepository attemptRepository;

    @Test
    void shouldPreventConcurrentDuplicateDelivery() throws Exception {

        NotificationEntity notification = new NotificationEntity();

        notification.setCustomerId("concurrent-" + UUID.randomUUID());
        notification.setNotificationType("KYC_APPROVED");
        notification.setTitle("KYC Approved");
        notification.setMessage("Concurrent delivery test");
        notification.setDeliveryStatus(NotificationStatus.PENDING);
        notification.setRead(false);

        NotificationEntity saved =
                notificationRepository.saveAndFlush(notification);

        String notificationId = saved.getNotificationId();

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);

        try {

            Future<?> first = executor.submit(() -> {
                startLatch.await();
                deliveryService.deliverNotification(notificationId);
                return null;
            });

            Future<?> second = executor.submit(() -> {
                startLatch.await();
                deliveryService.deliverNotification(notificationId);
                return null;
            });

            startLatch.countDown();

            first.get(10, TimeUnit.SECONDS);
            second.get(10, TimeUnit.SECONDS);

            NotificationEntity updated =
                    notificationRepository.findById(notificationId)
                            .orElseThrow();

            assertEquals(
                    NotificationStatus.SENT,
                    updated.getDeliveryStatus());

            assertEquals(
                    1,
                    attemptRepository.countByNotificationId(notificationId));

        } finally {
            executor.shutdownNow();
        }
    }
}