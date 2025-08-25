package com.examly.springapp.model;

import jakarta.persistence.*;

@Entity
@Table(name = "trainer_member_assignments",
       uniqueConstraints = @UniqueConstraint(columnNames = {"trainer_id", "member_id"}))
public class TrainerMemberAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Trainer (must have Role = TRAINER)
    @ManyToOne
    @JoinColumn(name = "trainer_id", nullable = false)
    private User trainer;

    // Member (must have Role = MEMBER)
    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private User member;

    public TrainerMemberAssignment() {}

    public TrainerMemberAssignment(User trainer, User member) {
        this.trainer = trainer;
        this.member = member;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getTrainer() { return trainer; }
    public void setTrainer(User trainer) { this.trainer = trainer; }

    public User getMember() { return member; }
    public void setMember(User member) { this.member = member; }
}
