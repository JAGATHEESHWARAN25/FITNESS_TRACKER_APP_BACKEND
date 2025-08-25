package com.examly.springapp.controller;

import com.examly.springapp.dto.AuthRequest;
import com.examly.springapp.dto.AuthResponse;
import com.examly.springapp.model.User;
import com.examly.springapp.repository.UserRepository;
import com.examly.springapp.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest req) {
        if (req.getUsername() == null || req.getEmail() == null || req.getPassword() == null || req.getRole() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "username, email, password and role are required"));
        }
        if (userRepository.existsByUsername(req.getUsername())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username already exists"));
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email already exists"));
        }

        User u = new User();
        u.setUsername(req.getUsername());
        u.setEmail(req.getEmail());
        u.setFullName(req.getFullName());
        u.setPhone(req.getPhone());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setRole(req.getRole());
        userRepository.save(u);

        return ResponseEntity.ok(Map.of("message", "User registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        // accept username OR email in 'username' field from client
        User u = userRepository.findByUsername(req.getUsername())
                   .or(() -> userRepository.findByEmail(req.getUsername()))
                   .orElse(null);
        if (u == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid username/email or password"));
        }

        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(u.getUsername(), req.getPassword())
            );
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid username/email or password"));
        }

        String token = jwtUtil.generateToken(u.getId(), u.getUsername(), u.getRole());
        return ResponseEntity.ok(new AuthResponse(u.getId(), token, u.getUsername(), u.getRole()));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null) return ResponseEntity.status(401).build();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .map(u -> ResponseEntity.ok(Map.of(
                        "id", u.getId(),
                        "username", u.getUsername(),
                        "email", u.getEmail(),
                        "fullName", u.getFullName(),
                        "phone", u.getPhone(),
                        "role", u.getRole().name()
                )))
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "User not found")));
    }
}
