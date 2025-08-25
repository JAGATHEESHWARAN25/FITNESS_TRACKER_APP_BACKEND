package com.examly.springapp.controller;

import com.examly.springapp.model.TrainerMemberAssignment;
import com.examly.springapp.service.TrainerMemberAssignmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/member")
@CrossOrigin(origins = "*")
public class MemberTrainerController {

    private final TrainerMemberAssignmentService service;

    public MemberTrainerController(TrainerMemberAssignmentService service) {
        this.service = service;
    }

    // ✅ Get trainer(s) for a member
    @GetMapping("/{memberId}/trainer")
    public ResponseEntity<List<TrainerMemberAssignment>> getTrainerForMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(service.getTrainerOfMember(memberId));
    }
}
