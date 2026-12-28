package com.bank.notification.dto;

import java.time.Instant;

import com.bank.notification.enums.NotificationStatus;

public class NotificationResponseDTO {

    private String notificationId;
    private String notificationType;
    private String title;
    private String message;
    private NotificationStatus deliveryStatus;
    private boolean read;
    private Instant createdAt;

    public NotificationResponseDTO() {
    }

    public String getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(NotificationStatus deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}