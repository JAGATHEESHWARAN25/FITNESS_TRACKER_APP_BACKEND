package com.examly.springapp.dto;

import jakarta.validation.constraints.NotNull;

public class AssignTemplateRequest {
  @NotNull(message = "trainerId is required")
  private Long trainerId;

  // Either memberId or username must be provided; memberId is preferred.
  private Long memberId;
  private String username;

  @NotNull(message = "templateId is required")
  private Long templateId;

  public Long getTrainerId() { return trainerId; }
  public void setTrainerId(Long trainerId) { this.trainerId = trainerId; }
  public Long getMemberId() { return memberId; }
  public void setMemberId(Long memberId) { this.memberId = memberId; }
  public String getUsername() { return username; }
  public void setUsername(String username) { this.username = username; }
  public Long getTemplateId() { return templateId; }
  public void setTemplateId(Long templateId) { this.templateId = templateId; }
}
