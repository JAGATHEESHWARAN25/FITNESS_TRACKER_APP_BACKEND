package com.examly.springapp.repository;

import com.examly.springapp.model.TrainerMemberAssignment;
import com.examly.springapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TrainerMemberAssignmentRepository extends JpaRepository<TrainerMemberAssignment, Long> {
    List<TrainerMemberAssignment> findByTrainer(User trainer);
    List<TrainerMemberAssignment> findByMember(User member);
    boolean existsByTrainerAndMember(User trainer, User member);
}
