package com.bank.notification.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.notification.dto.NotificationEventDTO;
import com.bank.notification.service.NotificationEventProcessingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/internal/notifications")
public class NotificationEventController {

    private final NotificationEventProcessingService processingService;

    // Constructor Injection
    public NotificationEventController(
            NotificationEventProcessingService processingService) {

        this.processingService = processingService;
    }

    // Receive notification events from trusted services
    @PostMapping("/events")
    public ResponseEntity<Void> receiveEvent(
            @Valid @RequestBody NotificationEventDTO event) {

        processingService.processEvent(event);

        return ResponseEntity.noContent().build();
    }
}