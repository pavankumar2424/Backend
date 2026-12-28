package com.bank.notification.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.bank.notification.dto.NotificationEventDTO;
import com.bank.notification.repository.NotificationRepository;
import com.bank.notification.repository.ProcessedEventRepository;
import com.bank.notification.repository.NotificationDeliveryAttemptRepository;
import static org.mockito.Mockito.doThrow;

import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@SpringBootTest
@ActiveProfiles("test")
class NotificationEventProcessingIntegrationTest {
	
	@MockitoSpyBean
	private NotificationDeliveryService deliveryService;

    @Autowired
    private NotificationEventProcessingService processingService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private ProcessedEventRepository processedEventRepository;

    @Autowired
    private NotificationDeliveryAttemptRepository attemptRepository;

    @Test
    void shouldPersistNotificationAndPreventDuplicateEvent() {

        String eventId = UUID.randomUUID().toString();
        String customerId = "notification-test-" + UUID.randomUUID();

        NotificationEventDTO event = new NotificationEventDTO();

        event.setEventId(eventId);
        event.setEventType("KYC_APPROVED");
        event.setCustomerId(customerId);
        event.setTitle("KYC Approved");
        event.setMessage("Your KYC verification has been approved.");

        // Process the event for the first time
        processingService.processEvent(event);

        var notifications =
                notificationRepository
                        .findByCustomerIdOrderByCreatedAtDesc(
                                customerId,
                                org.springframework.data.domain.PageRequest.of(0, 10));

        assertEquals(1, notifications.getTotalElements());

        var notification = notifications.getContent().get(0);

        assertEquals(
                com.bank.notification.enums.NotificationStatus.SENT,
                notification.getDeliveryStatus());

        assertTrue(processedEventRepository.existsById(eventId));

        assertEquals(
                1,
                attemptRepository.countByNotificationId(
                        notification.getNotificationId()));

        // Process the same event again
        processingService.processEvent(event);

        var afterDuplicate =
                notificationRepository
                        .findByCustomerIdOrderByCreatedAtDesc(
                                customerId,
                                org.springframework.data.domain.PageRequest.of(0, 10));

        assertEquals(1, afterDuplicate.getTotalElements());
    }
    @Test
    void shouldRollbackWhenDeliveryFails() {

        String eventId = UUID.randomUUID().toString();
        String customerId = "rollback-test-" + UUID.randomUUID();

        NotificationEventDTO event = new NotificationEventDTO();

        event.setEventId(eventId);
        event.setEventType("KYC_APPROVED");
        event.setCustomerId(customerId);
        event.setTitle("KYC Approved");
        event.setMessage("Testing transaction rollback");

        doThrow(new RuntimeException("Simulated delivery failure"))
                .when(deliveryService)
                .deliverNotification(
                        org.mockito.ArgumentMatchers.anyString());

        assertThrows(RuntimeException.class, () ->
                processingService.processEvent(event));

        // Verify notification was rolled back
        var notifications =
                notificationRepository
                        .findByCustomerIdOrderByCreatedAtDesc(
                                customerId,
                                org.springframework.data.domain.PageRequest.of(0, 10));

        assertEquals(0, notifications.getTotalElements());

        // Verify processed event was rolled back
        assertFalse(processedEventRepository.existsById(eventId));
    }
    @Test
    void shouldPreventConcurrentDuplicateNotifications() throws Exception {

        String eventId = UUID.randomUUID().toString();
        String customerId = "concurrent-test-" + UUID.randomUUID();

        NotificationEventDTO event = new NotificationEventDTO();

        event.setEventId(eventId);
        event.setEventType("KYC_APPROVED");
        event.setCustomerId(customerId);
        event.setTitle("KYC Approved");
        event.setMessage("Concurrent notification test");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);

        try {
            Future<Boolean> first = executor.submit(() -> {
                startLatch.await();

                try {
                    processingService.processEvent(event);
                    return true;
                } catch (Exception ex) {
                    return false;
                }
            });

            Future<Boolean> second = executor.submit(() -> {
                startLatch.await();

                try {
                    processingService.processEvent(event);
                    return true;
                } catch (Exception ex) {
                    return false;
                }
            });

            startLatch.countDown();

            first.get(10, TimeUnit.SECONDS);
            second.get(10, TimeUnit.SECONDS);

            var notifications =
                    notificationRepository
                            .findByCustomerIdOrderByCreatedAtDesc(
                                    customerId,
                                    org.springframework.data.domain.PageRequest.of(0, 10));

            assertEquals(1, notifications.getTotalElements());

            assertTrue(processedEventRepository.existsById(eventId));

        } finally {
            executor.shutdownNow();
        }
    }

}