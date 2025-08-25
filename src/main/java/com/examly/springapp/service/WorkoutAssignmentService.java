package com.examly.springapp.service;

import com.examly.springapp.model.User;
import com.examly.springapp.model.WorkoutAssignment;
import com.examly.springapp.model.WorkoutTemplate;
import com.examly.springapp.repository.UserRepository;
import com.examly.springapp.repository.WorkoutAssignmentRepository;
import com.examly.springapp.repository.WorkoutTemplateRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class WorkoutAssignmentService {

    @Autowired
    private WorkoutAssignmentRepository repo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private WorkoutTemplateRepository templateRepo;

    // Trainer assigns a custom workout to member by memberId
    public WorkoutAssignment assignWorkout(Long trainerId, Long memberId, WorkoutAssignment assignment) {
        User trainer = userRepo.findById(trainerId)
                .orElseThrow(() -> new RuntimeException("Trainer not found: " + trainerId));
        User member = userRepo.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found: " + memberId));

        assignment.setTrainer(trainer);
        assignment.setMember(member);

        return repo.save(assignment);
    }

    // Trainer assigns Admin template to member (by memberId or username)
    public WorkoutAssignment assignTemplateWorkout(Long trainerId, Long memberId, String username, Long templateId) {
        User trainer = userRepo.findById(trainerId)
                .orElseThrow(() -> new RuntimeException("Trainer not found: " + trainerId));

        User member = null;
        if (memberId != null) {
            member = userRepo.findById(memberId)
                    .orElseThrow(() -> new RuntimeException("Member not found with id: " + memberId));
        } else if (username != null && !username.isEmpty()) {
            member = userRepo.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Member not found with username: " + username));
        } else {
            throw new RuntimeException("Either memberId or username must be provided.");
        }

        WorkoutTemplate template = templateRepo.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found: " + templateId));

        WorkoutAssignment assignment = new WorkoutAssignment();
        assignment.setTrainer(trainer);
        assignment.setMember(member);
        assignment.setWorkoutName(template.getName());
        assignment.setAssignedDate(LocalDate.now());
        assignment.setDuration(template.getDefaultDuration());
        assignment.setTargetCalories(template.getEstimatedCalories());

        return repo.save(assignment);
    }

    public List<WorkoutAssignment> getAssignmentsByTrainer(Long trainerId) {
        User trainer = userRepo.findById(trainerId)
                .orElseThrow(() -> new RuntimeException("Trainer not found: " + trainerId));
        return repo.findByTrainer(trainer);
    }

    public List<WorkoutAssignment> getAssignmentsByMember(Long memberId) {
        User member = userRepo.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found: " + memberId));
        return repo.findByMember(member);
    }

    public WorkoutAssignment updateProgress(Long assignmentId, boolean completed, String notes) {
        WorkoutAssignment wa = repo.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found: " + assignmentId));

        wa.setCompleted(completed);
        wa.setProgressNotes(notes);

        return repo.save(wa);
    }
}
