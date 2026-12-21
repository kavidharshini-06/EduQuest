package com.eduquest.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "student_rewards", uniqueConstraints = {
    @UniqueConstraint(name = "uk_student_reward", columnNames = {"student_id", "reward_id"})
})
public class StudentReward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "reward_id", nullable = false)
    private Reward reward;

    @Column(name = "earned_at", nullable = false)
    private Instant earnedAt = Instant.now();

    public StudentReward() {}

    public StudentReward(Student student, Reward reward) {
        this.student = student;
        this.reward = reward;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Reward getReward() { return reward; }
    public void setReward(Reward reward) { this.reward = reward; }

    public Instant getEarnedAt() { return earnedAt; }
    public void setEarnedAt(Instant earnedAt) { this.earnedAt = earnedAt; }
}
