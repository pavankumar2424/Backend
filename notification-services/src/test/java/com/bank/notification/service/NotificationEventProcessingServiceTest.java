package com.bank.notification.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bank.notification.dto.NotificationEventDTO;
import com.bank.notification.entity.NotificationEntity;
import com.bank.notification.entity.ProcessedEventEntity;
import com.bank.notification.enums.NotificationStatus;
import com.bank.notification.repository.NotificationRepository;
import com.bank.notification.repository.ProcessedEventRepository;

@ExtendWith(MockitoExtension.class)
class NotificationEventProcessingServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private ProcessedEventRepository processedEventRepository;

    @Mock
    private NotificationDeliveryService notificationDeliveryService;

    @InjectMocks
    private NotificationEventProcessingService processingService;

    private NotificationEventDTO createEvent() {

        NotificationEventDTO event = new NotificationEventDTO();

        event.setEventId("event-1001");
        event.setEventType("KYC_APPROVED");
        event.setCustomerId("kyc-customer5@example.com");
        event.setTitle("KYC Approved");
        event.setMessage("Your KYC verification has been approved.");

        return event;
    }

    @Test
    void shouldCreateNotificationForNewEvent() {

        NotificationEventDTO event = createEvent();

        when(processedEventRepository.existsById("event-1001"))
                .thenReturn(false);

        when(notificationRepository.saveAndFlush(any(NotificationEntity.class)))
                .thenAnswer(invocation -> {
                    NotificationEntity notification =
                            invocation.getArgument(0);

                    notification.setNotificationId("notification-1001");

                    return notification;
                });

        processingService.processEvent(event);

        verify(notificationRepository, times(1))
                .saveAndFlush(argThat(notification ->
                        notification.getCustomerId()
                                .equals("kyc-customer5@example.com")
                        && notification.getDeliveryStatus()
                                == NotificationStatus.PENDING
                ));

        verify(processedEventRepository, times(1))
                .save(any(ProcessedEventEntity.class));

        verify(notificationDeliveryService, times(1))
                .deliverNotification("notification-1001");
    }

    @Test
    void shouldSkipDuplicateEvent() {

        NotificationEventDTO event = createEvent();

        when(processedEventRepository.existsById("event-1001"))
                .thenReturn(true);

        processingService.processEvent(event);

        verify(notificationRepository, never())
                .saveAndFlush(any(NotificationEntity.class));

        verify(processedEventRepository, never())
                .save(any(ProcessedEventEntity.class));

        verifyNoInteractions(notificationDeliveryService);
    }

    @Test
    void shouldRollbackWhenDeliveryFails() {

        NotificationEventDTO event = createEvent();

        when(processedEventRepository.existsById("event-1001"))
                .thenReturn(false);

        when(notificationRepository.saveAndFlush(any(NotificationEntity.class)))
                .thenAnswer(invocation -> {
                    NotificationEntity notification =
                            invocation.getArgument(0);

                    notification.setNotificationId("notification-1001");

                    return notification;
                });

        doThrow(new RuntimeException("Simulated delivery failure"))
                .when(notificationDeliveryService)
                .deliverNotification("notification-1001");

        assertThrows(RuntimeException.class, () ->
                processingService.processEvent(event));

        verify(notificationRepository)
                .saveAndFlush(any(NotificationEntity.class));

        verify(processedEventRepository)
                .save(any(ProcessedEventEntity.class));
    }
}