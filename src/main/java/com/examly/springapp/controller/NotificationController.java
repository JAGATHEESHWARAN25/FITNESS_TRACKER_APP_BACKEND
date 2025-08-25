package com.examly.springapp.controller;

import com.examly.springapp.model.Notification;
import com.examly.springapp.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService service;

    // Get unread notifications
    @GetMapping("/{userId}/unread")
    public List<Notification> getUnread(@PathVariable Long userId) {
        return service.getUnread(userId);
    }

    // Get all notifications
    @GetMapping("/{userId}")
    public List<Notification> getAll(@PathVariable Long userId) {
        return service.getAll(userId);
    }

    // Mark notification as read
    @PutMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id) {
        service.markAsRead(id);
    }
}
