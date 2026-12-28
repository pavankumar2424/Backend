package com.bank.notification.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.bank.notification.dto.NotificationResponseDTO;
import com.bank.notification.entity.NotificationEntity;
import com.bank.notification.repository.NotificationRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository) {

        this.notificationRepository = notificationRepository;
    }

    // Get customer notifications
    @Transactional(readOnly = true)
    public Page<NotificationResponseDTO> getNotifications(
            String customerId,
            int page,
            int size) {

        PageRequest pageable = PageRequest.of(
                Math.max(page, 0),
                Math.max(1, Math.min(size, 100))
        );

        return notificationRepository
                .findByCustomerIdOrderByCreatedAtDesc(
                        customerId, pageable)
                .map(this::mapToResponse);
    }

    // Mark notification as read
    @Transactional
    public NotificationResponseDTO markAsRead(
            String notificationId,
            String customerId) {

        NotificationEntity notification =
                notificationRepository
                        .findByNotificationIdAndCustomerId(
                                notificationId, customerId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Notification not found"));

        notification.setRead(true);

        return mapToResponse(notification);
    }

    // Count unread notifications
    @Transactional(readOnly = true)
    public long getUnreadCount(String customerId) {

        return notificationRepository
                .countByCustomerIdAndReadFalse(customerId);
    }

    // Convert entity to response DTO
    private NotificationResponseDTO mapToResponse(
            NotificationEntity notification) {

        NotificationResponseDTO response =
                new NotificationResponseDTO();

        response.setNotificationId(
                notification.getNotificationId());

        response.setNotificationType(
                notification.getNotificationType());

        response.setTitle(
                notification.getTitle());

        response.setMessage(
                notification.getMessage());

        response.setDeliveryStatus(
                notification.getDeliveryStatus());

        response.setRead(
                notification.isRead());

        response.setCreatedAt(
                notification.getCreatedAt());

        return response;
    }
}