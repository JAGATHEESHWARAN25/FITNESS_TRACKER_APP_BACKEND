// package com.examly.springapp.controller;

// import com.examly.springapp.model.WorkoutAssignment;
// import com.examly.springapp.service.WorkoutAssignmentService;
// import com.examly.springapp.dto.ProgressUpdateRequest;
// import com.examly.springapp.dto.AssignTemplateRequest;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.web.bind.annotation.*;

// import java.util.List;

// @RestController
// @RequestMapping("/api/assignments")
// public class WorkoutAssignmentController {

//     @Autowired
//     private WorkoutAssignmentService service;

//     // ================== CUSTOM WORKOUT ASSIGNMENT ==================
//     @PostMapping("/assign/{trainerId}/to/{memberId}")
//     @PreAuthorize("hasRole('TRAINER')")
//     public ResponseEntity<WorkoutAssignment> assignWorkout(
//             @PathVariable Long trainerId,
//             @PathVariable Long memberId,
//             @RequestBody WorkoutAssignment assignment) {
//         return ResponseEntity.ok(service.assignWorkout(trainerId, memberId, assignment));
//     }

//     // ================== TEMPLATE WORKOUT ASSIGNMENT ==================
//     @PostMapping("/assign-template")
//     @PreAuthorize("hasRole('TRAINER')")
//     public ResponseEntity<WorkoutAssignment> assignTemplateWorkout(
//             @RequestBody AssignTemplateRequest req) {
//         return ResponseEntity.ok(
//             service.assignTemplateWorkout(req.getTrainerId(), req.getMemberId(), req.getUsername(), req.getTemplateId())
//         );
//     }

//     // ================== VIEW ASSIGNMENTS ==================
//     @GetMapping("/trainer/{trainerId}")
//     @PreAuthorize("hasRole('TRAINER')")
//     public ResponseEntity<List<WorkoutAssignment>> getTrainerAssignments(@PathVariable Long trainerId) {
//         return ResponseEntity.ok(service.getAssignmentsByTrainer(trainerId));
//     }

//     @GetMapping("/member/{memberId}")
//     @PreAuthorize("hasRole('MEMBER')")
//     public ResponseEntity<List<WorkoutAssignment>> getMemberAssignments(@PathVariable Long memberId) {
//         return ResponseEntity.ok(service.getAssignmentsByMember(memberId));
//     }

//     // ================== PROGRESS ==================
//     @PutMapping("/{assignmentId}/progress")
//     @PreAuthorize("hasRole('MEMBER')")
//     public ResponseEntity<WorkoutAssignment> updateProgress(
//             @PathVariable Long assignmentId,
//             @RequestBody ProgressUpdateRequest req) {
//         return ResponseEntity.ok(
//             service.updateProgress(assignmentId, req.getCompleted(), req.getProgressNotes())
//         );
//     }
// }
package com.examly.springapp.controller;

import com.examly.springapp.model.WorkoutAssignment;
import com.examly.springapp.model.User;
import com.examly.springapp.service.WorkoutAssignmentService;
import com.examly.springapp.service.NotificationService;
import com.examly.springapp.repository.UserRepository;
import com.examly.springapp.dto.ProgressUpdateRequest;
import com.examly.springapp.dto.AssignTemplateRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class WorkoutAssignmentController {

    @Autowired
    private WorkoutAssignmentService service;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepo;

    // ================== CUSTOM WORKOUT ASSIGNMENT ==================
    @PostMapping("/assign/{trainerId}/to/{memberId}")
    @PreAuthorize("hasRole('TRAINER')")
    public ResponseEntity<WorkoutAssignment> assignWorkout(
            @PathVariable Long trainerId,
            @PathVariable Long memberId,
            @RequestBody WorkoutAssignment assignment) {

        WorkoutAssignment saved = service.assignWorkout(trainerId, memberId, assignment);

        // 🔔 Send notification to member
        User member = userRepo.findById(memberId).orElseThrow();
        User trainer = userRepo.findById(trainerId).orElseThrow();
        notificationService.sendNotification(
            member,
            "You have been assigned a new workout by Trainer " + trainer.getUsername()
        );

        return ResponseEntity.ok(saved);
    }

    // ================== TEMPLATE WORKOUT ASSIGNMENT ==================
    @PostMapping("/assign-template")
    @PreAuthorize("hasRole('TRAINER')")
    public ResponseEntity<WorkoutAssignment> assignTemplateWorkout(
            @RequestBody AssignTemplateRequest req) {

        WorkoutAssignment saved = service.assignTemplateWorkout(
            req.getTrainerId(), req.getMemberId(), req.getUsername(), req.getTemplateId()
        );

        // 🔔 Send notification to member
        User member = userRepo.findById(req.getMemberId()).orElseThrow();
        User trainer = userRepo.findById(req.getTrainerId()).orElseThrow();
        notificationService.sendNotification(
            member,
            "Trainer " + trainer.getUsername() + " assigned you a new workout template."
        );

        return ResponseEntity.ok(saved);
    }

    // ================== VIEW ASSIGNMENTS ==================
    @GetMapping("/trainer/{trainerId}")
    @PreAuthorize("hasRole('TRAINER')")
    public ResponseEntity<List<WorkoutAssignment>> getTrainerAssignments(@PathVariable Long trainerId) {
        return ResponseEntity.ok(service.getAssignmentsByTrainer(trainerId));
    }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<List<WorkoutAssignment>> getMemberAssignments(@PathVariable Long memberId) {
        return ResponseEntity.ok(service.getAssignmentsByMember(memberId));
    }

    // ================== PROGRESS ==================
    @PutMapping("/{assignmentId}/progress")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<WorkoutAssignment> updateProgress(
            @PathVariable Long assignmentId,
            @RequestBody ProgressUpdateRequest req) {

        WorkoutAssignment updated = service.updateProgress(
            assignmentId,
            req.getCompleted(),
            req.getProgressNotes()
        );

        // 🔔 Send notification to trainer
        User trainer = userRepo.findById(updated.getTrainer().getId()).orElseThrow();
        User member = userRepo.findById(updated.getMember().getId()).orElseThrow();
        notificationService.sendNotification(
            trainer,
            "Member " + member.getUsername() + " updated progress on workout assignment."
        );

        return ResponseEntity.ok(updated);
    }
}
