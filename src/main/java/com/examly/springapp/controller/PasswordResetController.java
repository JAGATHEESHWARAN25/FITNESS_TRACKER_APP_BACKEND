package com.examly.springapp.controller;

import com.examly.springapp.dto.PasswordResetConfirmRequest;
import com.examly.springapp.dto.PasswordResetRequest;
import com.examly.springapp.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

  private final PasswordResetService service;
  public PasswordResetController(PasswordResetService service) { this.service = service; }

  @PostMapping("/forgot-password")
  public ResponseEntity<?> forgot(@Valid @RequestBody PasswordResetRequest req) {
    service.requestReset(req);
    // Always 200 to avoid user enumeration
    return ResponseEntity.ok().body(new SimpleMessage("If the account exists, a reset email has been sent."));
  }

  @PostMapping("/reset-password")
  public ResponseEntity<?> reset(@Valid @RequestBody PasswordResetConfirmRequest req) {
    service.confirmReset(req);
    return ResponseEntity.ok().body(new SimpleMessage("Password has been reset."));
  }

  static class SimpleMessage {
    public String message;
    public SimpleMessage(String m) { this.message = m; }
  }
}
