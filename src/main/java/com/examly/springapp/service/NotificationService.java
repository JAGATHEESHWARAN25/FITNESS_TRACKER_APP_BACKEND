package com.examly.springapp.service;

import com.examly.springapp.model.Notification;
import com.examly.springapp.model.User;
import com.examly.springapp.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository repo;

    // Send notification to a user
    public void sendNotification(User user, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setMessage(message);
        repo.save(n);
    }

    // Get unread notifications for a user
    public List<Notification> getUnread(Long userId) {
        return repo.findByUser_IdAndReadFalseOrderByCreatedAtDesc(userId);
    }

    // Get all notifications for a user
    public List<Notification> getAll(Long userId) {
        return repo.findByUser_IdOrderByCreatedAtDesc(userId);
    }

    // Mark a notification as read
    public void markAsRead(Long id) {
        Notification n = repo.findById(id).orElseThrow();
        n.setRead(true);
        repo.save(n);
    }
}
