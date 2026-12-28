package com.bank.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.notification.entity.ProcessedEventEntity;

@Repository
public interface ProcessedEventRepository
        extends JpaRepository<ProcessedEventEntity, String> {

    // Check whether an event was already processed
    boolean existsByEventId(String eventId);
}