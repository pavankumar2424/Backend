package com.bank.notification.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import com.bank.notification.entity.NotificationEntity;
import com.bank.notification.enums.NotificationStatus;
import com.bank.notification.repository.NotificationRepository;

@SpringBootTest
@ActiveProfiles("test")
class NotificationDatabaseLockingTest {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void shouldAcquireDatabaseLock() {

        NotificationEntity notification = new NotificationEntity();

        notification.setCustomerId("test-customer");
        notification.setNotificationType("KYC_APPROVED");
        notification.setTitle("KYC Approved");
        notification.setMessage("Testing database locking");
        notification.setDeliveryStatus(NotificationStatus.PENDING);
        notification.setRead(false);

        NotificationEntity saved =
                notificationRepository.saveAndFlush(notification);

        assertNotNull(saved.getNotificationId());

        transactionTemplate.executeWithoutResult(status -> {

            NotificationEntity locked =
                    notificationRepository
                            .findByIdForUpdate(saved.getNotificationId())
                            .orElseThrow();

            assertEquals(
                    saved.getNotificationId(),
                    locked.getNotificationId());
        });
    }
}