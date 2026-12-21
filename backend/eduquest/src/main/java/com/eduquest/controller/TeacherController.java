package com.eduquest.controller;

import com.eduquest.dto.DashboardDtos;
import com.eduquest.entity.User;
import com.eduquest.repository.UserRepository;
import com.eduquest.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
public class TeacherController {

    private final UserRepository userRepository;
    private final DashboardService dashboardService;

    public TeacherController(UserRepository userRepository, DashboardService dashboardService) {
        this.userRepository = userRepository;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDtos.TeacherDashboardResponse> dashboard(Authentication auth) {
        User user = userRepository.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        return ResponseEntity.ok(dashboardService.getTeacherDashboard(user));
    }

    @GetMapping("/students")
    public ResponseEntity<List<DashboardDtos.StudentReportRow>> students(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(dashboardService.buildStudentReports(q));
    }
}
