package com.examly.springapp.service;

import com.examly.springapp.model.Role;
import com.examly.springapp.model.User;
import com.examly.springapp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminUserService {

    private final UserRepository userRepo;

    public AdminUserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    // Get all users by role (Trainer / Member)
    public List<User> getUsersByRole(Role role) {
        return userRepo.findByRole(role);
    }

    // Change a user's role
    public User changeRole(Long userId, Role newRole) {
        User user = userRepo.findById(userId).orElseThrow(() ->
            new RuntimeException("User not found with id " + userId));
        user.setRole(newRole);
        return userRepo.save(user);
    }

    // Activate/Deactivate user
    public User setActiveStatus(Long userId, boolean active) {
        User user = userRepo.findById(userId).orElseThrow(() ->
            new RuntimeException("User not found with id " + userId));
        user.setActive(active);
        return userRepo.save(user);
    }
}
