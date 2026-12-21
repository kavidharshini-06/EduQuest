package com.eduquest.controller;

import com.eduquest.dto.LearningDtos;
import com.eduquest.entity.Student;
import com.eduquest.entity.User;
import com.eduquest.repository.StudentRepository;
import com.eduquest.repository.UserRepository;
import com.eduquest.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizService quizService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public QuizController(QuizService quizService, StudentRepository studentRepository, UserRepository userRepository) {
        this.quizService = quizService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<LearningDtos.QuizResponse>> list(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) String q,
            Authentication auth) {
        Long studentId = studentRepository.findByUserEmailIgnoreCase(auth.getName()).map(Student::getId).orElse(null);
        return ResponseEntity.ok(quizService.getQuizzes(subjectId, q, studentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LearningDtos.QuizResponse> getById(@PathVariable Long id, Authentication auth) {
        boolean isStaff = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER") || a.getAuthority().equals("ROLE_ADMIN"));
        Long studentId = studentRepository.findByUserEmailIgnoreCase(auth.getName()).map(Student::getId).orElse(null);
        return ResponseEntity.ok(quizService.getQuizById(id, isStaff, studentId));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<LearningDtos.QuizResultResponse> submit(@PathVariable Long id,
                                                                  @Valid @RequestBody LearningDtos.QuizSubmissionRequest req,
                                                                  Authentication auth) {
        Student student = studentRepository.findByUserEmailIgnoreCase(auth.getName()).orElseThrow();
        return ResponseEntity.ok(quizService.submitQuiz(id, student, req.answers));
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<LearningDtos.QuizResultResponse>> myHistory(Authentication auth) {
        Student student = studentRepository.findByUserEmailIgnoreCase(auth.getName()).orElseThrow();
        return ResponseEntity.ok(quizService.getStudentQuizHistory(student.getId()));
    }

    @GetMapping("/results/recent")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<List<LearningDtos.QuizResultResponse>> recentResults() {
        return ResponseEntity.ok(quizService.getAllRecentResults());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<LearningDtos.QuizResponse> create(@Valid @RequestBody LearningDtos.QuizRequest req,
                                                            Authentication auth) {
        User creator = userRepository.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED).body(quizService.createQuiz(req, creator));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<LearningDtos.QuizResponse> update(@PathVariable Long id,
                                                            @Valid @RequestBody LearningDtos.QuizRequest req) {
        return ResponseEntity.ok(quizService.updateQuiz(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.ok(Map.of("message", "Quiz deleted successfully."));
    }

    @PostMapping("/{id}/questions")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<LearningDtos.QuestionResponse> addQuestion(@PathVariable Long id,
                                                                     @Valid @RequestBody LearningDtos.QuestionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(quizService.addQuestion(id, req));
    }

    @DeleteMapping("/questions/{questionId}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Map<String, String>> deleteQuestion(@PathVariable Long questionId) {
        quizService.deleteQuestion(questionId);
        return ResponseEntity.ok(Map.of("message", "Question deleted successfully."));
    }
}
