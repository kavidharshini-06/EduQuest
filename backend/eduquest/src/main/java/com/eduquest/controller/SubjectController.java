package com.eduquest.controller;

import com.eduquest.dto.LearningDtos;
import com.eduquest.entity.Student;
import com.eduquest.repository.StudentRepository;
import com.eduquest.service.SubjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    private final SubjectService subjectService;
    private final StudentRepository studentRepository;

    public SubjectController(SubjectService subjectService, StudentRepository studentRepository) {
        this.subjectService = subjectService;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public ResponseEntity<List<LearningDtos.SubjectResponse>> list(
            @RequestParam(required = false) String q,
            Authentication auth) {
        Long studentId = resolveStudentId(auth);
        return ResponseEntity.ok(subjectService.getSubjects(q, studentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LearningDtos.SubjectResponse> getById(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(subjectService.getSubjectById(id, resolveStudentId(auth)));
    }

    @PostMapping("/{id}/enroll")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, String>> enroll(@PathVariable Long id, Authentication auth) {
        Student student = studentRepository.findByUserEmailIgnoreCase(auth.getName()).orElseThrow();
        subjectService.enrollStudent(student, id);
        return ResponseEntity.ok(Map.of("message", "Enrolled in subject successfully."));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<LearningDtos.SubjectResponse> create(@Valid @RequestBody LearningDtos.SubjectRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subjectService.createSubject(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<LearningDtos.SubjectResponse> update(@PathVariable Long id,
                                                               @Valid @RequestBody LearningDtos.SubjectRequest req) {
        return ResponseEntity.ok(subjectService.updateSubject(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        subjectService.deleteSubject(id);
        return ResponseEntity.ok(Map.of("message", "Subject removed successfully."));
    }

    private Long resolveStudentId(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        return studentRepository.findByUserEmailIgnoreCase(auth.getName()).map(Student::getId).orElse(null);
    }
}
