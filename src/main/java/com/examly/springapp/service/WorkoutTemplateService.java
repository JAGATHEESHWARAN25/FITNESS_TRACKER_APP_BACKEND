package com.examly.springapp.service;

import com.examly.springapp.model.WorkoutTemplate;
import com.examly.springapp.repository.WorkoutTemplateRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WorkoutTemplateService {

    private final WorkoutTemplateRepository repository;

    public WorkoutTemplateService(WorkoutTemplateRepository repository) {
        this.repository = repository;
    }

    public List<WorkoutTemplate> getAllTemplates() {
        return repository.findAll();
    }

    public Optional<WorkoutTemplate> getById(Long id) {
        return repository.findById(id);
    }

    public WorkoutTemplate create(WorkoutTemplate template) {
        return repository.save(template);
    }

    public WorkoutTemplate update(Long id, WorkoutTemplate updated) {
        return repository.findById(id).map(existing -> {
            existing.setName(updated.getName());
            existing.setCategory(updated.getCategory());
            existing.setDescription(updated.getDescription());
            existing.setDefaultDuration(updated.getDefaultDuration());
            existing.setEstimatedCalories(updated.getEstimatedCalories());
            existing.setDifficulty(updated.getDifficulty());
            return repository.save(existing);
        }).orElseThrow(() -> new RuntimeException("WorkoutTemplate not found"));
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
