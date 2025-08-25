package com.examly.springapp.controller;

import com.examly.springapp.model.WorkoutTemplate;
import com.examly.springapp.service.WorkoutTemplateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/workout-templates")
@CrossOrigin(origins = "*")
public class WorkoutTemplateController {

  private final WorkoutTemplateService service;

  public WorkoutTemplateController(WorkoutTemplateService service) {
    this.service = service;
  }

  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  public ResponseEntity<WorkoutTemplate> create(@Valid @RequestBody WorkoutTemplate template) {
    return ResponseEntity.ok(service.create(template));
  }

  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{id}")
  public ResponseEntity<WorkoutTemplate> update(@PathVariable Long id,
                                                @Valid @RequestBody WorkoutTemplate updated) {
    return ResponseEntity.ok(service.update(id, updated));
  }

  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping
  public List<WorkoutTemplate> getAll() {
    return service.getAllTemplates();
  }

  @GetMapping("/{id}")
  public ResponseEntity<WorkoutTemplate> getById(@PathVariable Long id) {
    return service.getById(id).map(ResponseEntity::ok)
      .orElse(ResponseEntity.notFound().build());
  }
}
