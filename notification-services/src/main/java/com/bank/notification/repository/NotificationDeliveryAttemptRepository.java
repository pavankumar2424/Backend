package com.bank.notification.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.notification.entity.NotificationDeliveryAttemptEntity;

@Repository
public interface NotificationDeliveryAttemptRepository
        extends JpaRepository<NotificationDeliveryAttemptEntity, String> {

    // Get all attempts for a notification
    List<NotificationDeliveryAttemptEntity>
        findByNotificationIdOrderByAttemptNumberAsc(
                String notificationId);

    // Count delivery attempts
    long countByNotificationId(String notificationId);

    // Check whether an attempt number already exists
    boolean existsByNotificationIdAndAttemptNumber(
            String notificationId,
            int attemptNumber);
}