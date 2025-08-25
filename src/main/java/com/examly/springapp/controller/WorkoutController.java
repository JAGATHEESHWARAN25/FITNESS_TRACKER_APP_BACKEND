package com.examly.springapp.controller;

import com.examly.springapp.exception.WorkoutNotFoundException;
import com.examly.springapp.model.User;
import com.examly.springapp.model.Workout;
import com.examly.springapp.repository.UserRepository;
import com.examly.springapp.service.WorkoutService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:8081")
@RequestMapping("/api/workouts")
public class WorkoutController {

    private final WorkoutService service;
    private final UserRepository userRepository;

    public WorkoutController(WorkoutService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    // Fetch only workouts of logged-in user
    @GetMapping
    public List<Workout> getMyWorkouts(Authentication auth) {
        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return service.getByUser(user);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getWorkoutById(@PathVariable Long id, Authentication auth) {
        try {
            Workout w = service.getWorkoutById(id);
            if (!w.getUser().getUsername().equals(auth.getName())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ErrorMessage("You can only view your own workouts"));
            }
            return ResponseEntity.ok(w);
        } catch (WorkoutNotFoundException ex) {
            return ResponseEntity.status(404).body(new ErrorMessage(ex.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createWorkout(@Valid @RequestBody Workout workout, Authentication auth) {
        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        workout.setUser(user);
        return ResponseEntity.status(201).body(service.createWorkout(workout));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateWorkout(@PathVariable Long id,
                                           @Valid @RequestBody Workout updatedWorkout,
                                           Authentication auth) {
        try {
            Workout existing = service.getWorkoutById(id);
            if (!existing.getUser().getUsername().equals(auth.getName())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ErrorMessage("You can only update your own workouts"));
            }
            updatedWorkout.setUser(existing.getUser()); // keep same user
            return ResponseEntity.ok(service.updateWorkout(id, updatedWorkout));
        } catch (WorkoutNotFoundException ex) {
            return ResponseEntity.status(404).body(new ErrorMessage(ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWorkout(@PathVariable Long id, Authentication auth) {
        try {
            Workout existing = service.getWorkoutById(id);
            if (!existing.getUser().getUsername().equals(auth.getName())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ErrorMessage("You can only delete your own workouts"));
            }
            service.deleteWorkout(id);
            return ResponseEntity.noContent().build();
        } catch (WorkoutNotFoundException ex) {
            return ResponseEntity.status(404).body(new ErrorMessage(ex.getMessage()));
        }
    }

    // Small DTO for error messages
    static class ErrorMessage {
        private final String message;
        public ErrorMessage(String message) { this.message = message; }
        public String getMessage() { return message; }
    }
}
