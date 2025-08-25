package com.examly.springapp.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ProgressUpdateRequest {
  @NotNull(message = "completed is required")
  private Boolean completed;

  @Size(max = 1000, message = "progressNotes must be at most 1000 characters")
  private String progressNotes;

  public Boolean getCompleted() { return completed; }
  public void setCompleted(Boolean completed) { this.completed = completed; }
  public String getProgressNotes() { return progressNotes; }
  public void setProgressNotes(String progressNotes) { this.progressNotes = progressNotes; }
}
