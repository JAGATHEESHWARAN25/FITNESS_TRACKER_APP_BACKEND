package com.examly.springapp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "workouts")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})  // ✅ Prevents Hibernate proxy issues
public class Workout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Type must not be empty")
    private String type;

    @Min(value = 1, message = "Duration must be greater than 0")
    private int duration;

    @Min(value = 0, message = "Calories burned must be greater than or equal to 0")
    private int caloriesBurned;

    @NotNull(message = "Date must not be null")
    @PastOrPresent(message = "Date must not be a future date")
    private LocalDate date;

    private String notes;

    // ✅ prevent recursion: ignore 'workouts' field inside User when serializing
    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"workouts"})
    private User user;

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public int getCaloriesBurned() { return caloriesBurned; }
    public void setCaloriesBurned(int caloriesBurned) { this.caloriesBurned = caloriesBurned; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
