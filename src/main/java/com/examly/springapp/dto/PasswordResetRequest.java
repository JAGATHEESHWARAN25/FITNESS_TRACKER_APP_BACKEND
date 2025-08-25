package com.examly.springapp.dto;

import jakarta.validation.constraints.NotBlank;

public class PasswordResetRequest {
  @NotBlank
  private String identifier; // email or username

  public String getIdentifier() { return identifier; }
  public void setIdentifier(String identifier) { this.identifier = identifier; }
}
