package com.eduquest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public class DashboardDtos {

    public static class LeaderboardEntry {
        public int rank;
        public Long studentId;
        public String studentName;
        public String initials;
        public String villageDistrict;
        public String gradeLevel;
        public int totalPoints;
        public int currentLevel;
        public long badgesCount;
        public long completedLessons;
        public boolean currentUser;
    }

    public static class RewardItem {
        public Long id;
        public String code;
        public String name;
        public String nameTa;
        public String description;
        public String descriptionTa;
        public String badgeIcon;
        public String badgeColor;
        public int pointsBonus;
        public String criteriaType;
        public int criteriaThreshold;
        public boolean earned;
        public Instant earnedAt;
    }

    public static class DailyChallengeItem {
        public Long id;
        public String title;
        public String titleTa;
        public String description;
        public String challengeType;
        public int targetCount;
        public int rewardPoints;
        public boolean completed;
        public Instant completedAt;
    }

    public static class ActivityItem {
        public String type; // LESSON, QUIZ, BADGE
        public String title;
        public String subtitle;
        public int points;
        public Instant timestamp;
        public String icon;
        public String color;
    }

    public static class SubjectProgressItem {
        public Long subjectId;
        public String subjectName;
        public String subjectNameTa;
        public String colorTheme;
        public String iconName;
        public long totalLessons;
        public long completedLessons;
        public int completionPercentage;
        public Double averageQuizScore;
        public long quizAttempts;
    }

    public static class WeeklyActivityPoint {
        public String dayLabel;
        public String date;
        public int lessonsCompleted;
        public int quizzesAttempted;
        public int pointsEarned;
    }

    public static class StudentDashboardResponse {
        public AuthDtos.UserSummary profile;
        public long enrolledSubjects;
        public long completedLessons;
        public long totalLessons;
        public long quizzesAttempted;
        public double averageQuizScore;
        public int totalPoints;
        public int currentLevel;
        public int pointsToNextLevel;
        public int levelProgressPercentage;
        public int streakDays;
        public int leaderboardRank;
        public long totalStudents;
        public long badgesEarned;
        public long totalBadges;
        public Long resumeLessonId;
        public String resumeLessonTitle;
        public Long resumeSubjectId;
        public String resumeSubjectName;
        public List<RewardItem> earnedRewards;
        public List<DailyChallengeItem> dailyChallenges;
        public List<SubjectProgressItem> subjectProgress;
        public List<WeeklyActivityPoint> weeklyActivity;
        public List<ActivityItem> recentActivities;
        public List<LearningDtos.LessonResponse> recommendedLessons;
        public List<LearningDtos.QuizResponse> upcomingQuizzes;
    }

    public static class StudentReportRow {
        public Long studentId;
        public Long userId;
        public String fullName;
        public String email;
        public String phone;
        public String gradeLevel;
        public String schoolName;
        public String villageDistrict;
        public int totalPoints;
        public int currentLevel;
        public long completedLessons;
        public long quizzesAttempted;
        public double averageScore;
        public long badgesEarned;
        public boolean active;
        public Instant createdAt;
    }

    public static class TeacherDashboardResponse {
        public AuthDtos.UserSummary profile;
        public long totalStudents;
        public long totalSubjects;
        public long totalLessons;
        public long totalQuizzes;
        public double averageStudentScore;
        public long totalLessonsCompleted;
        public List<StudentReportRow> studentReports;
        public List<ActivityItem> recentStudentActivities;
        public List<SubjectPerformanceRow> subjectPerformance;
    }

    public static class SubjectPerformanceRow {
        public Long subjectId;
        public String subjectName;
        public long lessonCount;
        public long quizCount;
        public long enrolledStudents;
        public double averageQuizScore;
    }

    public static class PublicStatsResponse {
        public long totalStudents;
        public long totalTeachers;
        public long totalSubjects;
        public long totalLessons;
        public long totalQuizzes;
        public long totalQuestions;
        public long totalQuizAttempts;
        public double averageQuizScore;
        public long totalCompletedLessons;
        public boolean sampleDataIncluded;
    }

    public static class ContactRequest {
        @NotBlank(message = "Name is required")
        @Size(max = 120)
        public String name;
        @NotBlank(message = "Email is required")
        @Email(message = "Please enter a valid email address")
        public String email;
        @NotBlank(message = "Subject is required")
        @Size(max = 180)
        public String subject;
        @NotBlank(message = "Message is required")
        @Size(min = 10, max = 3000, message = "Message must be at least 10 characters")
        public String message;
    }

    public static class AdminOverviewResponse {
        public long totalUsers;
        public long totalStudents;
        public long totalTeachers;
        public long totalAdmins;
        public long totalSubjects;
        public long totalLessons;
        public long totalQuizzes;
        public long totalContactMessages;
        public List<StudentReportRow> students;
        public List<AuthDtos.UserSummary> users;
        public List<ContactMessageResponse> messages;
    }

    public static class ContactMessageResponse {
        public Long id;
        public String name;
        public String email;
        public String subject;
        public String message;
        public String status;
        public Instant createdAt;
    }
}
