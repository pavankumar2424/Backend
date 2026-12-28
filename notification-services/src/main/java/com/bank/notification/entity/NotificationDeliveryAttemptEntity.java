package com.bank.notification.entity;

import java.time.Instant;
import java.util.UUID;

import com.bank.notification.enums.DeliveryStatus;

import jakarta.persistence.*;

@Entity
@Table(
    name = "notification_delivery_attempts",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_notification_attempt",
            columnNames = {"notification_id", "attempt_number"}
        )
    }
)
public class NotificationDeliveryAttemptEntity {

    @Id
    @Column(name = "attempt_id", length = 36)
    private String attemptId;

    @Column(name = "notification_id", nullable = false, length = 36)
    private String notificationId;

    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", nullable = false, length = 20)
    private DeliveryStatus deliveryStatus;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "attempted_at", nullable = false, updatable = false)
    private Instant attemptedAt;

    public NotificationDeliveryAttemptEntity() {
    }

    @PrePersist
    public void onCreate() {

        if (attemptId == null) {
            attemptId = UUID.randomUUID().toString();
        }

        if (attemptedAt == null) {
            attemptedAt = Instant.now();
        }
    }

	public String getAttemptId() {
		return attemptId;
	}

	public void setAttemptId(String attemptId) {
		this.attemptId = attemptId;
	}

	public String getNotificationId() {
		return notificationId;
	}

	public void setNotificationId(String notificationId) {
		this.notificationId = notificationId;
	}

	public int getAttemptNumber() {
		return attemptNumber;
	}

	public void setAttemptNumber(int attemptNumber) {
		this.attemptNumber = attemptNumber;
	}

	public DeliveryStatus getDeliveryStatus() {
		return deliveryStatus;
	}

	public void setDeliveryStatus(DeliveryStatus deliveryStatus) {
		this.deliveryStatus = deliveryStatus;
	}

	public String getFailureReason() {
		return failureReason;
	}

	public void setFailureReason(String failureReason) {
		this.failureReason = failureReason;
	}

	public Instant getAttemptedAt() {
		return attemptedAt;
	}

	public void setAttemptedAt(Instant attemptedAt) {
		this.attemptedAt = attemptedAt;
	}

    
}