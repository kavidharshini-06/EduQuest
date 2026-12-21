package com.eduquest.controller;

import com.eduquest.dto.DashboardDtos;
import com.eduquest.entity.Student;
import com.eduquest.entity.StudentProgress;
import com.eduquest.repository.*;
import com.eduquest.service.DashboardService;
import com.eduquest.service.GamificationService;
import com.eduquest.service.LessonService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    private final StudentRepository studentRepository;
    private final LessonRepository lessonRepository;
    private final StudentProgressRepository progressRepository;
    private final QuizResultRepository quizResultRepository;
    private final DashboardService dashboardService;
    private final LessonService lessonService;
    private final GamificationService gamificationService;

    public ProgressController(StudentRepository studentRepository,
                              LessonRepository lessonRepository,
                              StudentProgressRepository progressRepository,
                              QuizResultRepository quizResultRepository,
                              DashboardService dashboardService,
                              LessonService lessonService,
                              GamificationService gamificationService) {
        this.studentRepository = studentRepository;
        this.lessonRepository = lessonRepository;
        this.progressRepository = progressRepository;
        this.quizResultRepository = quizResultRepository;
        this.dashboardService = dashboardService;
        this.lessonService = lessonService;
        this.gamificationService = gamificationService;
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> myProgress(Authentication auth) {
        Student student = studentRepository.findByUserEmailIgnoreCase(auth.getName()).orElseThrow();
        long totalLessons = lessonRepository.countByActiveTrue();
        long completed = progressRepository.countByStudentIdAndStatus(student.getId(), StudentProgress.Status.COMPLETED);
        long quizAttempts = quizResultRepository.countByStudentId(student.getId());
        Double avg = quizResultRepository.findAveragePercentageByStudentId(student.getId());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalLessons", totalLessons);
        data.put("completedLessons", completed);
        data.put("pendingLessons", Math.max(0, totalLessons - completed));
        data.put("quizzesAttempted", quizAttempts);
        data.put("averageQuizScore", avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0);
        data.put("totalPoints", student.getTotalPoints());
        data.put("currentLevel", student.getCurrentLevel());
        data.put("levelProgressPercentage", gamificationService.levelProgressPercentage(student.getTotalPoints()));
        data.put("subjectProgress", dashboardService.buildSubjectProgress(student.getId()));
        data.put("weeklyActivity", dashboardService.buildWeeklyActivity(student.getId()));
        data.put("lessons", lessonService.getLessons(null, null, null, student.getId()));
        return ResponseEntity.ok(data);
    }
}
