package com.examly.springapp.controller;

import com.examly.springapp.model.Role;
import com.examly.springapp.model.User;
import com.examly.springapp.service.AdminUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin(origins = "*")
public class AdminUserController {

    private final AdminUserService service;

    public AdminUserController(AdminUserService service) {
        this.service = service;
    }

    // ✅ Get all users OR filter by role
    @GetMapping
    public List<User> getUsers(@RequestParam(required = false) Role role) {
        if (role != null) {
            return service.getUsersByRole(role);
        }
        return service.getAllUsers();
    }

    // ✅ Change role of a user
    @PutMapping("/{id}/role")
    public ResponseEntity<User> changeRole(@PathVariable Long id, @RequestParam Role role) {
        return ResponseEntity.ok(service.changeRole(id, role));
    }

    // ✅ Activate / Deactivate user
    @PutMapping("/{id}/status")
    public ResponseEntity<User> setStatus(@PathVariable Long id, @RequestParam boolean active) {
        return ResponseEntity.ok(service.setActiveStatus(id, active));
    }
}
