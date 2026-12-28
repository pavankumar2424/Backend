package com.bank.notification.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.bank.notification.repository.NotificationRepository;
import com.bank.notification.repository.NotificationDeliveryAttemptRepository;

class NotificationDeliveryServiceTest {

    private NotificationDeliveryService deliveryService;

    @BeforeEach
    void setup() {

        NotificationRepository notificationRepository =
                mock(NotificationRepository.class);

        NotificationDeliveryAttemptRepository attemptRepository =
                mock(NotificationDeliveryAttemptRepository.class);

        deliveryService = new NotificationDeliveryService(
                notificationRepository,
                attemptRepository
        );

        ReflectionTestUtils.setField(
                deliveryService,
                "initialDelaySeconds",
                60L
        );
    }

    @Test
    void shouldCalculateFirstRetryAfter60Seconds() {

        Instant before = Instant.now();

        Instant retryAt =
                deliveryService.calculateNextRetryAt(1);

        long seconds =
                Duration.between(before, retryAt).getSeconds();

        assertTrue(seconds >= 59 && seconds <= 60);
    }

    @Test
    void shouldCalculateSecondRetryAfter120Seconds() {

        Instant before = Instant.now();

        Instant retryAt =
                deliveryService.calculateNextRetryAt(2);

        long seconds =
                Duration.between(before, retryAt).getSeconds();

        assertTrue(seconds >= 119 && seconds <= 120);
    }
}