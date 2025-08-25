package com.examly.springapp.controller;

import com.examly.springapp.model.TrainerMemberAssignment;
import com.examly.springapp.model.User;
import com.examly.springapp.repository.UserRepository;
import com.examly.springapp.service.TrainerMemberAssignmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@CrossOrigin(origins = "*")
public class TrainerViewAssignmentController {

    private final TrainerMemberAssignmentService service;
    private final UserRepository userRepo;

    public TrainerViewAssignmentController(TrainerMemberAssignmentService service, UserRepository userRepo) {
        this.service = service;
        this.userRepo = userRepo;
    }

    // ✅ Trainer gets their assigned members
    @GetMapping("/trainer/me")
    public ResponseEntity<List<TrainerMemberAssignment>> getMyMembers(Authentication auth) {
        User trainer = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("Trainer not found"));
        return ResponseEntity.ok(service.getMembersOfTrainer(trainer.getId()));
    }

    // ✅ Member gets their assigned trainer(s)
    @GetMapping("/member/me")
    public ResponseEntity<List<TrainerMemberAssignment>> getMyTrainer(Authentication auth) {
        User member = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("Member not found"));
        return ResponseEntity.ok(service.getTrainerOfMember(member.getId()));
    }
}
