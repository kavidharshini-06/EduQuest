package com.eduquest.controller;

import com.eduquest.dto.DashboardDtos;
import com.eduquest.entity.Student;
import com.eduquest.exception.ResourceNotFoundException;
import com.eduquest.repository.StudentRepository;
import com.eduquest.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
public class StudentController {

    private final StudentRepository studentRepository;
    private final DashboardService dashboardService;

    public StudentController(StudentRepository studentRepository, DashboardService dashboardService) {
        this.studentRepository = studentRepository;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDtos.StudentDashboardResponse> dashboard(Authentication auth) {
        Student student = studentRepository.findByUserEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));
        return ResponseEntity.ok(dashboardService.getStudentDashboard(student));
    }
}
