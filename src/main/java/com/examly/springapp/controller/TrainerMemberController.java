package com.examly.springapp.controller;

import com.examly.springapp.model.TrainerMemberAssignment;
import com.examly.springapp.service.TrainerMemberAssignmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trainer")
@CrossOrigin(origins = "*")
public class TrainerMemberController {

    private final TrainerMemberAssignmentService service;

    public TrainerMemberController(TrainerMemberAssignmentService service) {
        this.service = service;
    }

    // ✅ Get all members assigned to a trainer
    @GetMapping("/{trainerId}/members")
    public ResponseEntity<List<TrainerMemberAssignment>> getMembersForTrainer(@PathVariable Long trainerId) {
        return ResponseEntity.ok(service.getMembersOfTrainer(trainerId));
    }
}
