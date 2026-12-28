package com.bank.notification.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.bank.notification.dto.NotificationResponseDTO;
import com.bank.notification.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    // Get customer notifications
    @GetMapping
    public ResponseEntity<Page<NotificationResponseDTO>> getNotifications(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        String customerId = jwt.getSubject();

        Page<NotificationResponseDTO> response =
                notificationService.getNotifications(
                        customerId, page, size);

        return ResponseEntity.ok(response);
    }

    // Mark notification as read
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<NotificationResponseDTO> markAsRead(
            @PathVariable String notificationId,
            @AuthenticationPrincipal Jwt jwt) {

        String customerId = jwt.getSubject();

        NotificationResponseDTO response =
                notificationService.markAsRead(
                        notificationId, customerId);

        return ResponseEntity.ok(response);
    }
}