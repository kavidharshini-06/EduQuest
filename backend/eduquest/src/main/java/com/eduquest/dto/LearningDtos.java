package com.eduquest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class LearningDtos {

    public static class SubjectRequest {
        @NotBlank(message = "Subject name is required")
        @Size(max = 100)
        public String name;
        public String nameTa;
        @NotBlank(message = "Subject code is required")
        @Size(max = 20)
        public String code;
        @NotBlank(message = "Description is required")
        public String description;
        public String descriptionTa;
        public String iconName;
        public String imageUrl;
        public String colorTheme;
        public String learningLevel;
        public Long teacherId;
    }

    public static class SubjectResponse {
        public Long id;
        public String name;
        public String nameTa;
        public String code;
        public String description;
        public String descriptionTa;
        public String iconName;
        public String imageUrl;
        public String colorTheme;
        public String learningLevel;
        public Long teacherId;
        public String teacherName;
        public long lessonCount;
        public long quizCount;
        public long enrolledCount;
        public boolean enrolled;
        public long completedLessons;
        public int completionPercentage;
    }

    public static class LessonRequest {
        @NotNull(message = "Subject ID is required")
        public Long subjectId;
        @NotBlank(message = "Lesson title is required")
        @Size(max = 180)
        public String title;
        public String titleTa;
        @NotBlank(message = "Description is required")
        public String description;
        @NotBlank(message = "Content is required")
        public String content;
        public String category;
        public String difficultyLevel;
        public String resourceUrl;
        @Min(1)
        public Integer estimatedMinutes;
        @Min(5)
        public Integer pointsReward;
        public Integer orderIndex;
    }

    public static class LessonResponse {
        public Long id;
        public Long subjectId;
        public String subjectName;
        public String subjectCode;
        public String subjectColor;
        public String title;
        public String titleTa;
        public String description;
        public String content;
        public String category;
        public String difficultyLevel;
        public String resourceUrl;
        public int estimatedMinutes;
        public int pointsReward;
        public int orderIndex;
        public String completionStatus;
        public Instant completedAt;
        public Instant updatedAt;
    }

    public static class QuizRequest {
        @NotNull(message = "Subject ID is required")
        public Long subjectId;
        @NotBlank(message = "Quiz title is required")
        @Size(max = 180)
        public String title;
        public String titleTa;
        public String description;
        public String difficultyLevel;
        @Min(1)
        public Integer timeLimitMinutes;
        public Integer passingPercentage;
        public Integer pointsPerQuestion;
        public LocalDate dueDate;
    }

    public static class QuestionRequest {
        @NotBlank(message = "Question text is required")
        public String questionText;
        @NotBlank(message = "Option A is required")
        public String optionA;
        @NotBlank(message = "Option B is required")
        public String optionB;
        @NotBlank(message = "Option C is required")
        public String optionC;
        @NotBlank(message = "Option D is required")
        public String optionD;
        @NotBlank(message = "Correct option is required")
        public String correctOption;
        public String explanation;
        public Integer marks;
    }

    public static class QuizResponse {
        public Long id;
        public Long subjectId;
        public String subjectName;
        public String subjectColor;
        public String title;
        public String titleTa;
        public String description;
        public String difficultyLevel;
        public int timeLimitMinutes;
        public int passingPercentage;
        public int pointsPerQuestion;
        public LocalDate dueDate;
        public long questionCount;
        public int totalMarks;
        public Integer bestScorePercentage;
        public long attemptCount;
        public List<QuestionResponse> questions;
    }

    public static class QuestionResponse {
        public Long id;
        public String questionText;
        public String optionA;
        public String optionB;
        public String optionC;
        public String optionD;
        public String correctOption; // Only returned to teachers/admins or after quiz submission
        public String explanation;
        public int marks;
    }

    public static class QuizSubmissionRequest {
        @NotNull(message = "Answers map is required")
        public Map<Long, String> answers;
    }

    public static class QuestionResultDetail {
        public Long questionId;
        public String questionText;
        public String selectedOption;
        public String correctOption;
        public boolean correct;
        public String explanation;
        public int marksAwarded;
    }

    public static class QuizResultResponse {
        public Long id;
        public Long quizId;
        public String quizTitle;
        public String subjectName;
        public String studentName;
        public int totalQuestions;
        public int correctAnswers;
        public int incorrectAnswers;
        public int scoreMarks;
        public int totalMarks;
        public double percentage;
        public int pointsEarned;
        public boolean passed;
        public Instant attemptedAt;
        public List<QuestionResultDetail> details;
        public List<RewardNotification> newBadges;
        public Integer newTotalPoints;
        public Integer newLevel;
    }

    public static class RewardNotification {
        public Long id;
        public String code;
        public String name;
        public String nameTa;
        public String badgeIcon;
        public String badgeColor;
        public int pointsBonus;
    }

    public static class LessonCompletionResponse {
        public Long lessonId;
        public String status;
        public int pointsAwarded;
        public int totalPoints;
        public int currentLevel;
        public boolean alreadyCompleted;
        public List<RewardNotification> newBadges;
        public String message;
    }
}
