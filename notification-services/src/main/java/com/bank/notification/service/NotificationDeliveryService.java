package com.bank.notification.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.notification.entity.NotificationEntity;
import com.bank.notification.entity.NotificationDeliveryAttemptEntity;
import com.bank.notification.enums.DeliveryStatus;
import com.bank.notification.enums.NotificationStatus;
import com.bank.notification.repository.NotificationRepository;
import com.bank.notification.repository.NotificationDeliveryAttemptRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;

@Service
public class NotificationDeliveryService {
	
	@Value("${notification.retry.max-attempts:3}")
	private int maxAttempts;

	@Value("${notification.retry.initial-delay-seconds:60}")
	private long initialDelaySeconds;

    private final NotificationRepository notificationRepository;

    private final NotificationDeliveryAttemptRepository attemptRepository;

    public NotificationDeliveryService(
            NotificationRepository notificationRepository,
            NotificationDeliveryAttemptRepository attemptRepository) {

        this.notificationRepository = notificationRepository;
        this.attemptRepository = attemptRepository;
    }

    @Transactional
    public void deliverNotification(String notificationId) {

        NotificationEntity notification =
                notificationRepository.findByIdForUpdate(notificationId)

                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Notification not found"));

        NotificationStatus status = notification.getDeliveryStatus();

        if (status == NotificationStatus.SENT) {
            return;
        }

        // Check existing attempts
        long attempts =
                attemptRepository.countByNotificationId(notificationId);

        // Stop when maximum attempts are reached
        if (attempts >= maxAttempts) {
            return;
        }

        // Check whether the retry time has arrived
        if (status == NotificationStatus.FAILED) {

            Instant nextRetryAt = notification.getNextRetryAt();

            if (nextRetryAt == null ||
                    Instant.now().isBefore(nextRetryAt)) {
                return;
            }
        }

        // Only pending or eligible failed notifications can be delivered
        if (status != NotificationStatus.PENDING
                && status != NotificationStatus.FAILED) {
            return;
        }

        // Determine next attempt number
        int attemptNumber = Math.toIntExact(
                attemptRepository.countByNotificationId(notificationId) + 1
        );

        NotificationDeliveryAttemptEntity attempt =
                new NotificationDeliveryAttemptEntity();

        attempt.setNotificationId(notificationId);
        attempt.setAttemptNumber(attemptNumber);

        try {

            // For in-app delivery, the notification is already
            // stored and becomes available through the GET API.
            notification.setDeliveryStatus(NotificationStatus.SENT);
            notification.setNextRetryAt(null);

            attempt.setDeliveryStatus(DeliveryStatus.SUCCESS);

        } catch (RuntimeException ex) {

            notification.setDeliveryStatus(NotificationStatus.FAILED);

            attempt.setDeliveryStatus(DeliveryStatus.FAILED);
            attempt.setFailureReason("Notification delivery failed");

            if (attemptNumber < maxAttempts) {

                notification.setNextRetryAt(
                        calculateNextRetryAt(attemptNumber));

            } else {

                notification.setNextRetryAt(null);
            }
        }

        // Save delivery attempt history
        attemptRepository.save(attempt);

        // Save updated notification status
        notificationRepository.save(notification);
    }
     Instant calculateNextRetryAt(int attemptNumber) {

        long delaySeconds =
                initialDelaySeconds * (1L << (attemptNumber - 1));

        return Instant.now().plus(
                delaySeconds, ChronoUnit.SECONDS);
    }
}