package com.eduquest.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "student_daily_challenges", uniqueConstraints = {
    @UniqueConstraint(name = "uk_student_challenge_date", columnNames = {"student_id", "challenge_id", "challenge_date"})
})
public class StudentDailyChallenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "challenge_id", nullable = false)
    private DailyChallenge challenge;

    @Column(name = "challenge_date", nullable = false)
    private LocalDate challengeDate;

    @Column(nullable = false)
    private boolean completed = false;

    @Column(name = "completed_at")
    private Instant completedAt;

    public StudentDailyChallenge() {}

    public StudentDailyChallenge(Student student, DailyChallenge challenge, LocalDate challengeDate) {
        this.student = student;
        this.challenge = challenge;
        this.challengeDate = challengeDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public DailyChallenge getChallenge() { return challenge; }
    public void setChallenge(DailyChallenge challenge) { this.challenge = challenge; }

    public LocalDate getChallengeDate() { return challengeDate; }
    public void setChallengeDate(LocalDate challengeDate) { this.challengeDate = challengeDate; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
