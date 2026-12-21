package com.eduquest.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "grade_level", length = 50)
    private String gradeLevel = "Grade 8";

    @Column(name = "school_name", length = 150)
    private String schoolName = "Government Higher Secondary School";

    @Column(name = "village_district", length = 120)
    private String villageDistrict = "Rural Block";

    @Column(name = "total_points", nullable = false)
    private int totalPoints = 0;

    @Column(name = "current_level", nullable = false)
    private int currentLevel = 1;

    @Column(name = "streak_days", nullable = false)
    private int streakDays = 0;

    @Column(name = "last_activity_date")
    private LocalDate lastActivityDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_lesson_id")
    private Lesson lastLesson;

    public Student() {}

    public Student(User user, String gradeLevel, String schoolName, String villageDistrict) {
        this.user = user;
        this.gradeLevel = gradeLevel;
        this.schoolName = schoolName;
        this.villageDistrict = villageDistrict;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getGradeLevel() { return gradeLevel; }
    public void setGradeLevel(String gradeLevel) { this.gradeLevel = gradeLevel; }

    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String schoolName) { this.schoolName = schoolName; }

    public String getVillageDistrict() { return villageDistrict; }
    public void setVillageDistrict(String villageDistrict) { this.villageDistrict = villageDistrict; }

    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }

    public int getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(int currentLevel) { this.currentLevel = currentLevel; }

    public int getStreakDays() { return streakDays; }
    public void setStreakDays(int streakDays) { this.streakDays = streakDays; }

    public LocalDate getLastActivityDate() { return lastActivityDate; }
    public void setLastActivityDate(LocalDate lastActivityDate) { this.lastActivityDate = lastActivityDate; }

    public Lesson getLastLesson() { return lastLesson; }
    public void setLastLesson(Lesson lastLesson) { this.lastLesson = lastLesson; }
}
