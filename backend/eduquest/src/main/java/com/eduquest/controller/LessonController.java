package com.eduquest.controller;

import com.eduquest.dto.LearningDtos;
import com.eduquest.entity.Student;
import com.eduquest.entity.User;
import com.eduquest.repository.StudentRepository;
import com.eduquest.repository.UserRepository;
import com.eduquest.service.LessonService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    private final LessonService lessonService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public LessonController(LessonService lessonService, StudentRepository studentRepository, UserRepository userRepository) {
        this.lessonService = lessonService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<LearningDtos.LessonResponse>> list(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String q,
            Authentication auth) {
        Long studentId = studentRepository.findByUserEmailIgnoreCase(auth.getName()).map(Student::getId).orElse(null);
        return ResponseEntity.ok(lessonService.getLessons(subjectId, difficulty, q, studentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LearningDtos.LessonResponse> getById(@PathVariable Long id, Authentication auth) {
        Student student = studentRepository.findByUserEmailIgnoreCase(auth.getName()).orElse(null);
        return ResponseEntity.ok(lessonService.getLessonById(id, student));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<LearningDtos.LessonCompletionResponse> complete(@PathVariable Long id, Authentication auth) {
        Student student = studentRepository.findByUserEmailIgnoreCase(auth.getName()).orElseThrow();
        return ResponseEntity.ok(lessonService.markLessonCompleted(id, student));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<LearningDtos.LessonResponse> create(@Valid @RequestBody LearningDtos.LessonRequest req,
                                                              Authentication auth) {
        User user = userRepository.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED).body(lessonService.createLesson(req, user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<LearningDtos.LessonResponse> update(@PathVariable Long id,
                                                              @Valid @RequestBody LearningDtos.LessonRequest req) {
        return ResponseEntity.ok(lessonService.updateLesson(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.ok(Map.of("message", "Lesson deleted successfully."));
    }
}
