package com.bank.notification.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.notification.entity.NotificationEntity;
import java.util.List;
import com.bank.notification.enums.NotificationStatus;
import java.time.Instant;
import java.util.List;

import com.bank.notification.enums.NotificationStatus;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface NotificationRepository
        extends JpaRepository<NotificationEntity, String> {
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
	       SELECT n
	       FROM NotificationEntity n
	       WHERE n.notificationId = :notificationId
	       """)
	Optional<NotificationEntity> findByIdForUpdate(
	        @Param("notificationId") String notificationId);

    // Get notifications belonging to a customer
    Page<NotificationEntity> findByCustomerIdOrderByCreatedAtDesc(
            String customerId,
            Pageable pageable
    );

    // Find a notification and verify customer ownership
    Optional<NotificationEntity> findByNotificationIdAndCustomerId(
            String notificationId,
            String customerId
    );

    // Count unread notifications
    long countByCustomerIdAndReadFalse(
            String customerId
    );
    List<NotificationEntity> findTop20ByDeliveryStatusOrderByCreatedAtAsc(
            NotificationStatus deliveryStatus);
    List<NotificationEntity>
    findTop20ByDeliveryStatusAndNextRetryAtLessThanEqualOrderByNextRetryAtAsc(
            NotificationStatus deliveryStatus,
            Instant currentTime);
    
}