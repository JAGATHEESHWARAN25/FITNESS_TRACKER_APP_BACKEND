package com.examly.springapp.service;

import com.examly.springapp.model.Role;
import com.examly.springapp.model.TrainerMemberAssignment;
import com.examly.springapp.model.User;
import com.examly.springapp.repository.TrainerMemberAssignmentRepository;
import com.examly.springapp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrainerMemberAssignmentService {

    private final TrainerMemberAssignmentRepository repo;
    private final UserRepository userRepo;

    public TrainerMemberAssignmentService(TrainerMemberAssignmentRepository repo, UserRepository userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    public TrainerMemberAssignment assignMemberToTrainer(Long trainerId, Long memberId) {
        User trainer = userRepo.findById(trainerId).orElseThrow(() -> new RuntimeException("Trainer not found"));
        User member = userRepo.findById(memberId).orElseThrow(() -> new RuntimeException("Member not found"));

        if (trainer.getRole() != Role.TRAINER) {
            throw new RuntimeException("User " + trainerId + " is not a trainer");
        }
        if (member.getRole() != Role.MEMBER) {
            throw new RuntimeException("User " + memberId + " is not a member");
        }
        if (repo.existsByTrainerAndMember(trainer, member)) {
            throw new RuntimeException("This member is already assigned to this trainer");
        }

        TrainerMemberAssignment assignment = new TrainerMemberAssignment(trainer, member);
        return repo.save(assignment);
    }

    public List<TrainerMemberAssignment> getMembersOfTrainer(Long trainerId) {
        User trainer = userRepo.findById(trainerId).orElseThrow(() -> new RuntimeException("Trainer not found"));
        return repo.findByTrainer(trainer);
    }

    public List<TrainerMemberAssignment> getTrainerOfMember(Long memberId) {
        User member = userRepo.findById(memberId).orElseThrow(() -> new RuntimeException("Member not found"));
        return repo.findByMember(member);
    }

    public void removeAssignment(Long assignmentId) {
        repo.deleteById(assignmentId);
    }
}
