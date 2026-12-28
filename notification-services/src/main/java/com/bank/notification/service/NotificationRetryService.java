package com.bank.notification.service;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bank.notification.entity.NotificationEntity;
import com.bank.notification.enums.NotificationStatus;
import com.bank.notification.repository.NotificationDeliveryAttemptRepository;
import com.bank.notification.repository.NotificationRepository;

@Service
public class NotificationRetryService {

    private final NotificationRepository notificationRepository;
    private final NotificationDeliveryAttemptRepository attemptRepository;
    private final NotificationDeliveryService deliveryService;

    private final int maxAttempts;

    public NotificationRetryService(
            NotificationRepository notificationRepository,
            NotificationDeliveryAttemptRepository attemptRepository,
            NotificationDeliveryService deliveryService,
            @Value("${notification.retry.max-attempts:3}")
            int maxAttempts) {

        this.notificationRepository = notificationRepository;
        this.attemptRepository = attemptRepository;
        this.deliveryService = deliveryService;
        this.maxAttempts = maxAttempts;
    }

    public void retryFailedNotifications() {

    	List<NotificationEntity> failedNotifications =
    	        notificationRepository
    	                .findTop20ByDeliveryStatusAndNextRetryAtLessThanEqualOrderByNextRetryAtAsc(
    	                        NotificationStatus.FAILED,
    	                        Instant.now());
        for (NotificationEntity notification : failedNotifications) {

            String notificationId = notification.getNotificationId();

            long attempts =
                    attemptRepository.countByNotificationId(notificationId);

            if (attempts >= maxAttempts) {
                continue;
            }

            try {
                deliveryService.deliverNotification(notificationId);

            } catch (RuntimeException ex) {
                // Log the failure without exposing sensitive data
                org.slf4j.LoggerFactory
                        .getLogger(NotificationRetryService.class)
                        .warn("Notification retry failed for ID: {}",
                                notificationId);
            }
        }
    }
}
