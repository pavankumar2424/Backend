package com.bank.notification.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.notification.dto.NotificationEventDTO;
import com.bank.notification.entity.NotificationEntity;
import com.bank.notification.entity.ProcessedEventEntity;
import com.bank.notification.enums.NotificationStatus;
import com.bank.notification.repository.NotificationRepository;
import com.bank.notification.repository.ProcessedEventRepository;

@Service
public class NotificationEventProcessingService {

    private final NotificationRepository notificationRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final NotificationDeliveryService notificationDeliveryService;

    public NotificationEventProcessingService(
            NotificationRepository notificationRepository,
            ProcessedEventRepository processedEventRepository,
            NotificationDeliveryService notificationDeliveryService) {

        this.notificationRepository = notificationRepository;
        this.processedEventRepository = processedEventRepository;
        this.notificationDeliveryService = notificationDeliveryService;
    }

    @Transactional
    public void processEvent(NotificationEventDTO event) {

        // Check duplicate event
        if (processedEventRepository.existsById(event.getEventId())) {
            return;
        }

        // Create notification
        NotificationEntity notification = new NotificationEntity();

        notification.setCustomerId(event.getCustomerId());
        notification.setNotificationType(event.getEventType());
        notification.setTitle(event.getTitle());
        notification.setMessage(event.getMessage());
        notification.setDeliveryStatus(NotificationStatus.PENDING);
        notification.setRead(false);

        NotificationEntity savedNotification =
                notificationRepository.saveAndFlush(notification);

        // Record processed event
        ProcessedEventEntity processedEvent =
                new ProcessedEventEntity();

        processedEvent.setEventId(event.getEventId());
        processedEvent.setEventType(event.getEventType());

        processedEventRepository.save(processedEvent);

        // Deliver notification
        notificationDeliveryService.deliverNotification(
                savedNotification.getNotificationId());
    }
}