package com.examly.springapp.repository;

import com.examly.springapp.model.WorkoutAssignment;
import com.examly.springapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkoutAssignmentRepository extends JpaRepository<WorkoutAssignment, Long> {
    List<WorkoutAssignment> findByTrainer(User trainer);
    List<WorkoutAssignment> findByMember(User member);
}
