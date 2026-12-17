package com.letmehaveabreak.notification.controller;

import com.letmehaveabreak.notification.entity.Notification;
import com.letmehaveabreak.notification.service.NotificationService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    public List<Notification> getAll() {
        return service.getAll();
    }

    @GetMapping("/employee/{employeeId}")
    public List<Notification> getByEmployee(
            @PathVariable Long employeeId) {

        return service.getByRecipient(employeeId);
    }

    @GetMapping("/employee/{employeeId}/unread")
    public Map<String, Long> getUnreadCount(
            @PathVariable Long employeeId) {

        return Map.of(
                "unreadCount",
                service.getUnreadCount(employeeId)
        );
    }

    @PostMapping("/{id}/read")
    public Notification markAsRead(@PathVariable Long id) {
        return service.markAsRead(id);
    }

    @PostMapping("/employee/{employeeId}/read-all")
    public Map<String, String> markAllAsRead(
            @PathVariable Long employeeId) {

        service.markAllAsRead(employeeId);

        return Map.of("status", "success");
    }
}
