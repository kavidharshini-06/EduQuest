package com.eduquest.service;

import com.eduquest.dto.LearningDtos;
import com.eduquest.entity.*;
import com.eduquest.exception.ResourceNotFoundException;
import com.eduquest.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class LessonService {

    private final LessonRepository lessonRepository;
    private final SubjectRepository subjectRepository;
    private final StudentProgressRepository progressRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GamificationService gamificationService;

    public LessonService(LessonRepository lessonRepository,
                         SubjectRepository subjectRepository,
                         StudentProgressRepository progressRepository,
                         StudentRepository studentRepository,
                         EnrollmentRepository enrollmentRepository,
                         GamificationService gamificationService) {
        this.lessonRepository = lessonRepository;
        this.subjectRepository = subjectRepository;
        this.progressRepository = progressRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.gamificationService = gamificationService;
    }

    public List<LearningDtos.LessonResponse> getLessons(Long subjectId, String difficulty, String query, Long studentId) {
        List<Lesson> lessons = lessonRepository.searchLessons(subjectId, difficulty, query);
        Map<Long, StudentProgress> progressMap = new HashMap<>();
        if (studentId != null) {
            for (StudentProgress sp : progressRepository.findByStudentIdOrderByUpdatedAtDesc(studentId)) {
                progressMap.put(sp.getLesson().getId(), sp);
            }
        }
        return lessons.stream().map(l -> toResponse(l, progressMap.get(l.getId()))).toList();
    }

    @Transactional
    public LearningDtos.LessonResponse getLessonById(Long id, Student detachedStudent) {
        Lesson lesson = lessonRepository.findById(id)
                .filter(Lesson::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found."));
        Student student = detachedStudent != null
                ? studentRepository.findById(detachedStudent.getId()).orElse(detachedStudent)
                : null;
        StudentProgress progress = null;
        if (student != null) {
            progress = progressRepository.findByStudentIdAndLessonId(student.getId(), id).orElse(null);
            if (progress == null) {
                progress = new StudentProgress();
                progress.setStudent(student);
                progress.setSubject(lesson.getSubject());
                progress.setLesson(lesson);
                progress.setStatus(StudentProgress.Status.IN_PROGRESS);
                progress = progressRepository.save(progress);
            }
            student.setLastLesson(lesson);
            studentRepository.save(student);
            if (!enrollmentRepository.existsByStudentIdAndSubjectId(student.getId(), lesson.getSubject().getId())) {
                enrollmentRepository.save(new Enrollment(student, lesson.getSubject()));
            }
        }
        return toResponse(lesson, progress);
    }

    @Transactional
    public LearningDtos.LessonCompletionResponse markLessonCompleted(Long lessonId, Student detachedStudent) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .filter(Lesson::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found."));
        Student student = studentRepository.findById(detachedStudent.getId()).orElse(detachedStudent);

        StudentProgress sp = progressRepository.findByStudentIdAndLessonId(student.getId(), lessonId)
                .orElseGet(() -> {
                    StudentProgress created = new StudentProgress();
                    created.setStudent(student);
                    created.setSubject(lesson.getSubject());
                    created.setLesson(lesson);
                    return created;
                });

        LearningDtos.LessonCompletionResponse resp = new LearningDtos.LessonCompletionResponse();
        resp.lessonId = lessonId;

        if (sp.getStatus() == StudentProgress.Status.COMPLETED) {
            resp.alreadyCompleted = true;
            resp.status = "COMPLETED";
            resp.pointsAwarded = 0;
            resp.totalPoints = student.getTotalPoints();
            resp.currentLevel = student.getCurrentLevel();
            resp.newBadges = List.of();
            resp.message = "You have already completed this lesson.";
            return resp;
        }

        sp.setStatus(StudentProgress.Status.COMPLETED);
        sp.setPointsEarned(lesson.getPointsReward());
        sp.setCompletedAt(Instant.now());
        progressRepository.save(sp);

        student.setLastLesson(lesson);
        gamificationService.addPointsAndTouchStreak(student, lesson.getPointsReward());
        gamificationService.checkDailyChallengeProgress(student, "COMPLETE_LESSON");
        List<LearningDtos.RewardNotification> badges = gamificationService.evaluateAndAwardBadges(student);

        if (!enrollmentRepository.existsByStudentIdAndSubjectId(student.getId(), lesson.getSubject().getId())) {
            enrollmentRepository.save(new Enrollment(student, lesson.getSubject()));
        }

        resp.alreadyCompleted = false;
        resp.status = "COMPLETED";
        resp.pointsAwarded = lesson.getPointsReward();
        resp.totalPoints = student.getTotalPoints();
        resp.currentLevel = student.getCurrentLevel();
        resp.newBadges = badges;
        resp.message = "Lesson completed! You earned " + lesson.getPointsReward() + " points.";
        return resp;
    }

    @Transactional
    public LearningDtos.LessonResponse createLesson(LearningDtos.LessonRequest req, User creator) {
        Subject subject = subjectRepository.findById(req.subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found."));
        Lesson l = new Lesson();
        l.setSubject(subject);
        l.setTitle(req.title.trim());
        l.setTitleTa(req.titleTa);
        l.setDescription(req.description.trim());
        l.setContent(req.content.trim());
        l.setCategory(req.category != null && !req.category.isBlank() ? req.category.trim() : "Core Concept");
        l.setDifficultyLevel(req.difficultyLevel != null && !req.difficultyLevel.isBlank() ? req.difficultyLevel.trim() : "Beginner");
        l.setResourceUrl(req.resourceUrl);
        l.setEstimatedMinutes(req.estimatedMinutes != null ? req.estimatedMinutes : 15);
        l.setPointsReward(req.pointsReward != null ? req.pointsReward : 25);
        l.setOrderIndex(req.orderIndex != null ? req.orderIndex : (int) lessonRepository.countBySubjectIdAndActiveTrue(subject.getId()) + 1);
        l.setCreatedBy(creator);
        return toResponse(lessonRepository.save(l), null);
    }

    @Transactional
    public LearningDtos.LessonResponse updateLesson(Long id, LearningDtos.LessonRequest req) {
        Lesson l = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found."));
        if (req.subjectId != null && !req.subjectId.equals(l.getSubject().getId())) {
            Subject subject = subjectRepository.findById(req.subjectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Subject not found."));
            l.setSubject(subject);
        }
        l.setTitle(req.title.trim());
        l.setTitleTa(req.titleTa);
        l.setDescription(req.description.trim());
        l.setContent(req.content.trim());
        if (req.category != null && !req.category.isBlank()) l.setCategory(req.category.trim());
        if (req.difficultyLevel != null && !req.difficultyLevel.isBlank()) l.setDifficultyLevel(req.difficultyLevel.trim());
        l.setResourceUrl(req.resourceUrl);
        if (req.estimatedMinutes != null) l.setEstimatedMinutes(req.estimatedMinutes);
        if (req.pointsReward != null) l.setPointsReward(req.pointsReward);
        if (req.orderIndex != null) l.setOrderIndex(req.orderIndex);
        return toResponse(lessonRepository.save(l), null);
    }

    @Transactional
    public void deleteLesson(Long id) {
        Lesson l = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found."));
        l.setActive(false);
        lessonRepository.save(l);
    }

    public LearningDtos.LessonResponse toResponse(Lesson l, StudentProgress sp) {
        LearningDtos.LessonResponse dto = new LearningDtos.LessonResponse();
        dto.id = l.getId();
        dto.subjectId = l.getSubject().getId();
        dto.subjectName = l.getSubject().getName();
        dto.subjectCode = l.getSubject().getCode();
        dto.subjectColor = l.getSubject().getColorTheme();
        dto.title = l.getTitle();
        dto.titleTa = l.getTitleTa();
        dto.description = l.getDescription();
        dto.content = l.getContent();
        dto.category = l.getCategory();
        dto.difficultyLevel = l.getDifficultyLevel();
        dto.resourceUrl = l.getResourceUrl();
        dto.estimatedMinutes = l.getEstimatedMinutes();
        dto.pointsReward = l.getPointsReward();
        dto.orderIndex = l.getOrderIndex();
        dto.completionStatus = sp != null ? sp.getStatus().name() : "NOT_STARTED";
        dto.completedAt = sp != null ? sp.getCompletedAt() : null;
        dto.updatedAt = l.getUpdatedAt();
        return dto;
    }
}
