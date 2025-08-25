package com.examly.springapp.repository;

import com.examly.springapp.model.PasswordResetToken;
import com.examly.springapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
  Optional<PasswordResetToken> findByTokenAndUsedFalse(String token);
  long countByUserAndCreatedAtAfter(User user, Instant after);
}
