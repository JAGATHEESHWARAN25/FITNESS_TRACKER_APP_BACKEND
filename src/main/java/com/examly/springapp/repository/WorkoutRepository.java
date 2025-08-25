package com.examly.springapp.repository;

import com.examly.springapp.model.User;
import com.examly.springapp.model.Workout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {
    // ✅ both variants so existing service/controller code compiles
    List<Workout> findByUser(User user);
    List<Workout> findByUserId(Long userId);
}
