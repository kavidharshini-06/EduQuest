package com.eduquest.controller;

import com.eduquest.dto.DashboardDtos;
import com.eduquest.entity.Student;
import com.eduquest.repository.StudentRepository;
import com.eduquest.service.GamificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    private final GamificationService gamificationService;
    private final StudentRepository studentRepository;

    public LeaderboardController(GamificationService gamificationService, StudentRepository studentRepository) {
        this.gamificationService = gamificationService;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public ResponseEntity<List<DashboardDtos.LeaderboardEntry>> getLeaderboard(Authentication auth) {
        Long studentId = studentRepository.findByUserEmailIgnoreCase(auth.getName()).map(Student::getId).orElse(null);
        return ResponseEntity.ok(gamificationService.getLeaderboard(studentId));
    }
}
