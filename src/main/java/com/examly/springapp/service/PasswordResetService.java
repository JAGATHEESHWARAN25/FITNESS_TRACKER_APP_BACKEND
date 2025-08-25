package com.examly.springapp.service;

import com.examly.springapp.dto.PasswordResetConfirmRequest;
import com.examly.springapp.dto.PasswordResetRequest;
import com.examly.springapp.model.PasswordResetToken;
import com.examly.springapp.model.User;
import com.examly.springapp.repository.PasswordResetTokenRepository;
import com.examly.springapp.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import jakarta.mail.MessagingException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class PasswordResetService {

  private static final int EXPIRY_MINUTES = 30;
  private static final int MAX_REQUESTS_PER_HOUR = 3;
  private static final Pattern STRONG_PW =
      Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,128}$");

  private final UserRepository userRepository;
  private final PasswordResetTokenRepository tokenRepository;
  private final PasswordEncoder passwordEncoder;
  private final EmailService emailService;
  private final SecureRandom secureRandom = new SecureRandom();

  public PasswordResetService(UserRepository userRepository,
                              PasswordResetTokenRepository tokenRepository,
                              PasswordEncoder passwordEncoder,
                              EmailService emailService) {
    this.userRepository = userRepository;
    this.tokenRepository = tokenRepository;
    this.passwordEncoder = passwordEncoder;
    this.emailService = emailService;
  }

  @Transactional
  public void requestReset(PasswordResetRequest req) {
    Optional<User> userOpt = userRepository.findByEmail(req.getIdentifier());
    if (userOpt.isEmpty()) {
      userOpt = userRepository.findByUsername(req.getIdentifier());
    }
    if (userOpt.isEmpty()) {
      return; // Always silent to prevent enumeration
    }

    User user = userOpt.get();

    // Rate limit
    Instant oneHourAgo = Instant.now().minus(1, ChronoUnit.HOURS);
    long recent = tokenRepository.countByUserAndCreatedAtAfter(user, oneHourAgo);
    if (recent >= MAX_REQUESTS_PER_HOUR) {
      return;
    }

    String token = generateToken();
    Instant now = Instant.now();
    Instant expiresAt = now.plus(EXPIRY_MINUTES, ChronoUnit.MINUTES);
    tokenRepository.save(new PasswordResetToken(user, token, now, expiresAt));

    try {
      emailService.sendPasswordReset(user, token);
    } catch (MessagingException | UnsupportedEncodingException e) {
      // Log the error but don't leak info to client
      e.printStackTrace();
    }
  }

  @Transactional
  public void confirmReset(PasswordResetConfirmRequest req) {
    PasswordResetToken prt = tokenRepository.findByTokenAndUsedFalse(req.getToken())
        .orElseThrow(() -> new IllegalArgumentException("Invalid or used token"));
    if (prt.getExpiresAt().isBefore(Instant.now())) {
      throw new IllegalArgumentException("Token expired");
    }
    if (!isStrong(req.getNewPassword())) {
      throw new IllegalArgumentException("Password must be 8+ chars with upper, lower, and number");
    }
    User user = prt.getUser();
    user.setPassword(passwordEncoder.encode(req.getNewPassword()));
    prt.setUsed(true);
    userRepository.save(user);
    tokenRepository.save(prt);
  }

  private boolean isStrong(String pw) {
    return STRONG_PW.matcher(pw).matches();
  }

  private String generateToken() {
    byte[] bytes = new byte[48];
    secureRandom.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }
}
