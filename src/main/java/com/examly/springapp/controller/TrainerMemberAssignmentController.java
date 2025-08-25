package com.examly.springapp.controller;

import com.examly.springapp.model.TrainerMemberAssignment;
import com.examly.springapp.service.TrainerMemberAssignmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/assignments")
@CrossOrigin(origins = "*")
public class TrainerMemberAssignmentController {

    private final TrainerMemberAssignmentService service;

    public TrainerMemberAssignmentController(TrainerMemberAssignmentService service) {
        this.service = service;
    }

    // ✅ Assign member to trainer
    @PostMapping("/assign")
    public ResponseEntity<TrainerMemberAssignment> assign(
            @RequestParam Long trainerId,
            @RequestParam Long memberId) {
        return ResponseEntity.ok(service.assignMemberToTrainer(trainerId, memberId));
    }

    // ✅ Get all members of a trainer
    @GetMapping("/trainer/{trainerId}")
    public List<TrainerMemberAssignment> getMembers(@PathVariable Long trainerId) {
        return service.getMembersOfTrainer(trainerId);
    }

    // ✅ Get trainer(s) of a member
    @GetMapping("/member/{memberId}")
    public List<TrainerMemberAssignment> getTrainer(@PathVariable Long memberId) {
        return service.getTrainerOfMember(memberId);
    }

    // ✅ Remove assignment
    @DeleteMapping("/{assignmentId}")
    public ResponseEntity<Void> delete(@PathVariable Long assignmentId) {
        service.removeAssignment(assignmentId);
        return ResponseEntity.noContent().build();
    }
}
