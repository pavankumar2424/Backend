package com.bank.notification.entity;

import java.time.Instant;
import java.util.UUID;

import com.bank.notification.enums.NotificationStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "notifications")
public class NotificationEntity {

    @Id
    @Column(name = "notification_id", length = 36)
    private String notificationId;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "notification_type", nullable = false)
    private String notificationType;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "message", nullable = false, length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", nullable = false)
    private NotificationStatus deliveryStatus;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
    
    @Column(name = "next_retry_at")
    private Instant nextRetryAt;

    public NotificationEntity() {
    }

    public Instant getNextRetryAt() {
		return nextRetryAt;
	}

	public void setNextRetryAt(Instant nextRetryAt) {
		this.nextRetryAt = nextRetryAt;
	}

	@PrePersist
    public void onCreate() {

        if (notificationId == null) {
            notificationId = UUID.randomUUID().toString();
        }

        if (deliveryStatus == null) {
            deliveryStatus = NotificationStatus.PENDING;
        }

        if (createdAt == null) {
            createdAt = Instant.now();
        }

        updatedAt = createdAt;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = Instant.now();
    }

	public String getNotificationId() {
		return notificationId;
	}

	public void setNotificationId(String notificationId) {
		this.notificationId = notificationId;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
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

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}

   
}