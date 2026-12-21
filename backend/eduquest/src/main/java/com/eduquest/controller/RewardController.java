package com.eduquest.controller;

import com.eduquest.dto.DashboardDtos;
import com.eduquest.entity.Student;
import com.eduquest.repository.StudentRepository;
import com.eduquest.service.GamificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    private final GamificationService gamificationService;
    private final StudentRepository studentRepository;

    public RewardController(GamificationService gamificationService, StudentRepository studentRepository) {
        this.gamificationService = gamificationService;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> myRewards(Authentication auth) {
        Student student = studentRepository.findByUserEmailIgnoreCase(auth.getName()).orElse(null);
        if (student == null) {
            return ResponseEntity.ok(Map.of(
                    "totalPoints", 0,
                    "currentLevel", 1,
                    "pointsToNextLevel", GamificationService.POINTS_PER_LEVEL,
                    "levelProgressPercentage", 0,
                    "streakDays", 0,
                    "rewards", List.of(),
                    "dailyChallenges", List.of()
            ));
        }
        List<DashboardDtos.RewardItem> rewards = gamificationService.getAllRewardsForStudent(student.getId());
        List<DashboardDtos.DailyChallengeItem> challenges = gamificationService.getDailyChallengesForStudent(student.getId());
        return ResponseEntity.ok(Map.of(
                "totalPoints", student.getTotalPoints(),
                "currentLevel", student.getCurrentLevel(),
                "pointsToNextLevel", gamificationService.pointsToNextLevel(student.getTotalPoints()),
                "levelProgressPercentage", gamificationService.levelProgressPercentage(student.getTotalPoints()),
                "streakDays", student.getStreakDays(),
                "rewards", rewards,
                "dailyChallenges", challenges
        ));
    }
}
